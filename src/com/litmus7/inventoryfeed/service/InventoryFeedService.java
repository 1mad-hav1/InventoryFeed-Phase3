package com.litmus7.inventoryfeed.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.litmus7.inventoryfeed.constant.ErrorCodeConstants;
import com.litmus7.inventoryfeed.dao.InventoryFeedDAO;
import com.litmus7.inventoryfeed.dto.InventoryRecord;
import com.litmus7.inventoryfeed.exception.InventoryDAOException;
import com.litmus7.inventoryfeed.exception.InventoryServiceException;
import com.litmus7.inventoryfeed.exception.TextFileException;
import com.litmus7.inventoryfeed.util.TextFileUtil;
import com.litmus7.inventoryfeed.util.ValidationUtil;

public class InventoryFeedService {
	
	private static final Logger logger = LogManager.getLogger(InventoryFeedService.class);
	private static final InventoryFeedDAO inventoryFeedDao = new InventoryFeedDAO();

	public Map<String, Integer> processInventoryFolder(String rootFolderName) throws InventoryServiceException {

		logger.trace("Entering processInventoryFolder for folder - {}", rootFolderName);
		Map<String, Integer> processedFilesInfo = new HashMap<>();
		int processedFiles = 0;
		int corruptedFiles = 0;
		
		if (!ValidationUtil.isDirectoryPresent(rootFolderName)) {
			logger.warn("Root folder \"{}\" does not exist. Error Code: {} ", rootFolderName, ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
			throw new InventoryServiceException("Root folder does not exist: " + rootFolderName,
					ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
		}

		String inputFolderPath = rootFolderName + File.separator + "input";
		if (!ValidationUtil.isDirectoryPresent(inputFolderPath)) {
			logger.warn("input folder missing inside \"{}\". Error Code: {} ", rootFolderName, ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
			throw new InventoryServiceException("input folder missing inside: " + rootFolderName,
					ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
		}

		try (DirectoryStream<Path> stream = Files.newDirectoryStream(Paths.get(inputFolderPath), "*.csv")) {
			for (Path path : stream) {
				if (Files.isRegularFile(path)) {
					try {
						logger.info("Processing file {}",path.getFileName().toString());
						processedFiles++;
						List<InventoryRecord> inventoryRecords = TextFileUtil.readInventoryRecords(path.toString(), ",");
						if (inventoryRecords.isEmpty()) {
							String targetFolder = rootFolderName + File.separator + "error";
							TextFileUtil.moveFile(path.toString(), targetFolder);
							corruptedFiles++;
							logger.info("No records found in {}. Moved to {} folder",path.getFileName().toString(), "error");
						}

						if (inventoryFeedDao.createInventoryRecords(inventoryRecords)) {
							String targetFolder = rootFolderName + File.separator + "processed";
							TextFileUtil.moveFile(path.toString(), targetFolder);
							logger.info("Successfully processed {}. Moved to {} folder",path.getFileName().toString(), "processed");
						} else {
							String targetFolder = rootFolderName + File.separator + "error";
							TextFileUtil.moveFile(path.toString(), targetFolder);
							corruptedFiles++;
							logger.info("Failed to process {}. Moved to {} folder",path.getFileName().toString(), "error");
						}
						
					} catch (TextFileException e) {
						if (e.getErrorCode().equals(ErrorCodeConstants.FILE_MOVE_IO_ERROR_CODE)) {
							// log failed to move the corresponding file
							logger.error("Failed to move {}. Error code: {} ",path.getFileName().toString(), ErrorCodeConstants.FILE_MOVE_IO_ERROR_CODE, e);
							System.out.println("Failed to move " + path.toString());
						} else if (e.getErrorCode().equals(ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE)) {
							// log corrupted file
							logger.error("{} contains corrupted entries. Error code: {} ",path.getFileName().toString(), ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE, e);
							String targetFolder = rootFolderName + File.separator + "error";
							try {
								TextFileUtil.moveFile(path.toString(), targetFolder);
								corruptedFiles++;
								logger.info("Successfully moved {} to {} folder",path.getFileName().toString(), "error");
							} catch (TextFileException e1) {
								// log failed to move the corresponding file
								logger.error("Failed to move {} to {} folder",path.getFileName().toString(), "error");
							}
						} else if (e.getErrorCode().equals(ErrorCodeConstants.FILE_READ_IO_ERROR_CODE)) {
							// log failed to read the corresponding file
							logger.error("IO Error occured while reading {}",path.getFileName().toString(), e);
						}
					} catch (InventoryDAOException e) {
						//  log the failure occurred in dao
						if (e.getErrorCode().equals(ErrorCodeConstants.DB_CONNECTION_ERROR_CODE))
							logger.error("Failed to establish database connection - while inserting records from {}",path.getFileName().toString(), e);
						else {
							logger.error("{} - for file - {}. Error Code: {} ", e.getMessage(), path.getFileName().toString(), e.getErrorCode(), e);
						}
					}
				}

			}
		} catch (IOException e) {
			logger.error("IO Error occured while fetching files from {} folder -. Error Code: {} ", inputFolderPath, ErrorCodeConstants.IO_EXCEPTION_ERROR_CODE, e);
			throw new InventoryServiceException("Failed to retrieve files", e, ErrorCodeConstants.READ_FILE_LIST_ERROR_CODE);
		}
		processedFilesInfo.put("processed", processedFiles);
		processedFilesInfo.put("error", corruptedFiles);
		return processedFilesInfo;
	}

}
