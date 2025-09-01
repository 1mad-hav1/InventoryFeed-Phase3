package com.litmus7.inventoryfeed.util;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.litmus7.inventoryfeed.constant.ErrorCodeConstants;
import com.litmus7.inventoryfeed.dto.InventoryRecord;
import com.litmus7.inventoryfeed.exception.TextFileException;

public class TextFileUtil {

	private static final Logger logger = LogManager.getLogger(TextFileUtil.class);

	public static List<InventoryRecord> readInventoryRecords(String inputFileName, String delimiter)
			throws TextFileException {

		List<InventoryRecord> inventoryRecords = new ArrayList<>();
		try (BufferedReader br = new BufferedReader(new FileReader(inputFileName))) {
			int sku, quantity;
			double price;
			String productName;

			InventoryRecord inventoryRecord;
			
			String recordFromFile = br.readLine();
			//Checking for header
			if (recordFromFile.toLowerCase().contains("sku") && recordFromFile.toLowerCase().contains("product name")
					&& recordFromFile.toLowerCase().contains("quantity")
					&& recordFromFile.toLowerCase().contains("price"))
				recordFromFile = br.readLine();

			while (recordFromFile != null) {
				if (!recordFromFile.trim().isEmpty()) {
					StringTokenizer inventoryRecordTokens = new StringTokenizer(recordFromFile, delimiter);
					if (inventoryRecordTokens.countTokens() != 4) {
						throw new TextFileException("File contains corrupted rows",
								ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE);
					}
					try {
						sku = Integer.parseInt(inventoryRecordTokens.nextToken());
						productName = inventoryRecordTokens.nextToken();
						quantity = Integer.parseInt(inventoryRecordTokens.nextToken());
						price = Double.parseDouble(inventoryRecordTokens.nextToken());

						inventoryRecord = new InventoryRecord(sku, quantity, productName, price);

						inventoryRecords.add(inventoryRecord);
					} catch (Exception e) {
						logger.info(
								"Exception occured while processing {} file contents. Classifying file as corrupted file. Error code {}. ",
								inputFileName, ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE, e);
						throw new TextFileException("File contains corrupted rows",
								ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE);
					}
				}
				recordFromFile = br.readLine();
			}
		} catch (FileNotFoundException e) {
			logger.error("{} File not found. Error code: {}. ", inputFileName,
					ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE, e);
			throw new TextFileException("File not found", e, ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE);
		} catch (IOException e) {
			logger.error("{} File couldn't process due to IO Error. Error code: {}. ", inputFileName,
					ErrorCodeConstants.FILE_READ_IO_ERROR_CODE, e);
			throw new TextFileException("Failed due to IO error", e, ErrorCodeConstants.FILE_READ_IO_ERROR_CODE);
		}

		return inventoryRecords;

	}

	public static void moveFile(String sourceFilePathStr, String targetFolderPathStr) throws TextFileException {
		Path sourceFilePath = Paths.get(sourceFilePathStr);
		Path targetFolderPath = Paths.get(targetFolderPathStr);
		try {
			if (!Files.exists(targetFolderPath)) {
				Files.createDirectories(targetFolderPath);
			}

			Path targetFilePath = targetFolderPath.resolve(sourceFilePath.getFileName());

			Files.move(sourceFilePath, targetFilePath, StandardCopyOption.REPLACE_EXISTING);

		} catch (IOException e) {
			logger.error("Failed to move {} to {} due to IO Error. Error code: {}. ", sourceFilePathStr,
					targetFolderPathStr, ErrorCodeConstants.FILE_MOVE_IO_ERROR_CODE, e);
			throw new TextFileException("Failed to move file due to an IO error", e,
					ErrorCodeConstants.FILE_MOVE_IO_ERROR_CODE);
		}
	}
}
