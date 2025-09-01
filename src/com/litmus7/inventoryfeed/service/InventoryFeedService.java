package com.litmus7.inventoryfeed.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.litmus7.inventoryfeed.constant.ErrorCodeConstants;
import com.litmus7.inventoryfeed.dao.InventoryFeedDAO;
import com.litmus7.inventoryfeed.dto.InventoryRecord;
import com.litmus7.inventoryfeed.exception.DatabaseException;
import com.litmus7.inventoryfeed.exception.InventoryDAOException;
import com.litmus7.inventoryfeed.exception.InventoryServiceException;
import com.litmus7.inventoryfeed.exception.TextFileException;
import com.litmus7.inventoryfeed.util.DatabaseUtil;
import com.litmus7.inventoryfeed.util.TextFileUtil;
import com.litmus7.inventoryfeed.util.ValidationUtil;

public class InventoryFeedService {

	private static final Logger logger = LogManager.getLogger(InventoryFeedService.class);
	private static final InventoryFeedDAO inventoryFeedDao = new InventoryFeedDAO();

	public Map<String, Integer> processInventoryFolder(String rootFolderName) throws InventoryServiceException {

		logger.trace("Entering processInventoryFolder for folder - {}", rootFolderName);
		Map<String, Integer> processedFilesInfo = new HashMap<>();
		Map<Future<?>, String> processFileTaskMap = new HashMap<>();
		AtomicInteger totalFilesAccessed = new AtomicInteger(0);
		AtomicInteger corruptedFiles = new AtomicInteger(0);

		if (!ValidationUtil.isDirectoryPresent(rootFolderName)) {
			logger.warn("Root folder \"{}\" does not exist. Error Code: {} ", rootFolderName,
					ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
			throw new InventoryServiceException("Root folder does not exist: " + rootFolderName,
					ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
		}

		String inputFolderPath = rootFolderName + File.separator + "input";
		if (!ValidationUtil.isDirectoryPresent(inputFolderPath)) {
			logger.warn("input folder missing inside \"{}\". Error Code: {} ", rootFolderName,
					ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
			throw new InventoryServiceException("input folder missing inside: " + rootFolderName,
					ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
		}

		try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(inputFolderPath), "*.csv")) {
			ExecutorService executor = Executors.newFixedThreadPool(5);
			for (Path path : stream) {
				if (Files.isRegularFile(path)) {
					Runnable fileProcessingTask = () -> {
						try {
							logger.info("Processing file {}", path.getFileName().toString());
							totalFilesAccessed.incrementAndGet();
							List<InventoryRecord> inventoryRecords = TextFileUtil.readInventoryRecords(path.toString(),
									",");
							if (inventoryRecords.isEmpty()) {
								String targetFolder = rootFolderName + File.separator + "error";
								TextFileUtil.moveFile(path.toString(), targetFolder);
								corruptedFiles.incrementAndGet();
								logger.info("No records found in {}. Moved to {} folder", path.getFileName().toString(),
										"error");
							} else {
								Connection connection = null;
								try {
									connection = DatabaseUtil.getConnection();
									connection.setAutoCommit(false);
									if (inventoryFeedDao.createInventoryRecords(inventoryRecords, connection)) {
										connection.commit();
										String targetFolder = rootFolderName + File.separator + "processed";
										TextFileUtil.moveFile(path.toString(), targetFolder);
										logger.info("Successfully processed {}. Moved to {} folder",
												path.getFileName().toString(), "processed");
									}
								} catch (DatabaseException e) {
									logger.error("Failed to establish database connection. Error Code: {} ",
											ErrorCodeConstants.DB_CONNECTION_ERROR_CODE, e);
								} catch (InventoryDAOException e) {
									if (connection != null) {
										try {
											connection.rollback();
										} catch (SQLException rollbackEx) {
											logger.warn("Failed to rollback data. Error code: {} ",
													ErrorCodeConstants.DB_ROLLBACK_FAIL_ERROR_CODE, e);
										}
									}
									logger.error("{} - for file - {}. Error Code: {} ", e.getMessage(),
											path.getFileName().toString(), e.getErrorCode(), e);
									String targetFolder = rootFolderName + File.separator + "error";
									TextFileUtil.moveFile(path.toString(), targetFolder);
									corruptedFiles.incrementAndGet();
									logger.info("Failed to process {}. Moved to {} folder",
											path.getFileName().toString(), "error");
								} catch (SQLException e) {
									logger.warn("Failed to set autocommit off for {} ", path.getFileName().toString(),
											e);
								} finally {
									if (connection != null) {
										try {
											connection.setAutoCommit(true); // reset to default
											connection.close();
										} catch (SQLException e) {
											logger.warn("Failed to close or reset connection for file {}",
													path.getFileName().toString(), e);
										}
									}
								}

							}

						} catch (TextFileException e) {
							if (e.getErrorCode().equals(ErrorCodeConstants.FILE_MOVE_IO_ERROR_CODE)) {
								// log failed to move the corresponding file
								logger.error("Failed to move {}. Error code: {} ", path.getFileName().toString(),
										ErrorCodeConstants.FILE_MOVE_IO_ERROR_CODE, e);
							} else if (e.getErrorCode().equals(ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE)) {
								// log corrupted file
								logger.error("{} contains corrupted entries. Error code: {} ",
										path.getFileName().toString(), ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE, e);
								String targetFolder = rootFolderName + File.separator + "error";
								try {
									TextFileUtil.moveFile(path.toString(), targetFolder);
									corruptedFiles.incrementAndGet();
									logger.info("Successfully moved {} to {} folder", path.getFileName().toString(),
											"error");
								} catch (TextFileException e1) {
									// log failed to move the corresponding file
									logger.error("Failed to move {} to {} folder", path.getFileName().toString(),
											"error");
								}
							} else if (e.getErrorCode().equals(ErrorCodeConstants.FILE_READ_IO_ERROR_CODE)) {
								// log failed to read the corresponding file
								logger.error("IO Error occured while reading {}", path.getFileName().toString(), e);
							}
						}
					};
					Future<?> future = executor.submit(fileProcessingTask);
					processFileTaskMap.put(future, path.toString());
				}

			}
			executor.shutdown();
			try {
			    if (!executor.awaitTermination(10, TimeUnit.MINUTES)) {
			        List<Runnable> pendingTasks = executor.shutdownNow();
			        logger.warn("Forced shutdown. {} tasks never started.", pendingTasks.size());
			        
			        // printing file names that did not complete processing
			        processFileTaskMap.forEach((future, fileName) -> {
			            if (!future.isDone()) {
			                logger.warn("Processing of the file {} not completed  ", fileName);
			            }
			        });
			    }
			} catch (InterruptedException e) {
			    logger.error("Shutdown interrupted. Forcing shutdown now.", e);
			    List<Runnable> pendingTasks = executor.shutdownNow();
			    logger.error("Tasks cancelled: {}", pendingTasks.size());
			    Thread.currentThread().interrupt();
			}
		} catch (IOException e) {
			logger.error("IO Error occured while fetching files from {} folder -. Error Code: {} ", inputFolderPath,
					ErrorCodeConstants.IO_EXCEPTION_ERROR_CODE, e);
			throw new InventoryServiceException("Failed to retrieve files", e,
					ErrorCodeConstants.READ_FILE_LIST_ERROR_CODE);
		}
		processedFilesInfo.put("totalFilesAccessed", totalFilesAccessed.get());
		processedFilesInfo.put("error", corruptedFiles.get());
		return processedFilesInfo;
	}

}
