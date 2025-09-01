package com.litmus7.inventoryfeed.controller;

import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.litmus7.inventoryfeed.dto.Response;
import com.litmus7.inventoryfeed.exception.InventoryServiceException;
import com.litmus7.inventoryfeed.service.InventoryFeedService;
import com.litmus7.inventoryfeed.util.ErrorCodeUtil;

public class InventoryFeedController {

	private static final Logger logger = LogManager.getLogger(InventoryFeedController.class);
	private static final InventoryFeedService inventoryFeedService = new InventoryFeedService();

	public Response<Void> processInventoryFolder(String inputFolderName) {

		logger.trace("Entering processInventoryFolder for folder: {}", inputFolderName);
		Response<Void> response = new Response<Void>(false, "");

		if (inputFolderName == null || inputFolderName.trim().isEmpty()) {
			response.setMessage("Enter valid folder name");
			logger.info("Empty folder name entered - {}", inputFolderName);
			return response;
		}

		try {
			Map<String, Integer> processedFilesInfo = inventoryFeedService.processInventoryFolder(inputFolderName);
			response.setSuccess(true);

			if (processedFilesInfo.get("totalFilesAccessed") != 0) {
				response.setMessage("CSV Files processed successfully");
				int addedFiles = processedFilesInfo.get("totalFilesAccessed") - processedFilesInfo.get("error");
				if (processedFilesInfo.get("error") == 0)
					response.setMessage(
							response.getMessage() + "\n Inventory records from all files were successfully added.");
				else if (processedFilesInfo.get("error") == processedFilesInfo.get("totalFilesAccessed"))
					response.setMessage(
							response.getMessage() + "\n All csv files from the folder were corrupted.");
				else {
					response.setMessage(response.getMessage() + "\n Inventory records from " + addedFiles
							+ " files were successfully added." + "\n" + processedFilesInfo.get("error")
							+ " were corrupted files.");
				}
				logger.info(
						"CSV Files processed successfully for folder {}. \t Total number of files processed: {}, Number of files added to DB: {}, Number of corrupted files: {} ",
						inputFolderName, processedFilesInfo.get("totalFilesAccessed"), addedFiles,
						processedFilesInfo.get("error"));
			}
		} catch (InventoryServiceException e) {
			response.setMessage(ErrorCodeUtil.getErrorMessage(e.getErrorCode()));
			logger.error("Failed to process folder - {}", inputFolderName, e);
		}

		return response;
	}

}
