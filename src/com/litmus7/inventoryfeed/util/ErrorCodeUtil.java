package com.litmus7.inventoryfeed.util;

import java.util.HashMap;
import java.util.Map;

import com.litmus7.inventoryfeed.constant.ErrorCodeConstants;
import com.litmus7.inventoryfeed.constant.MessageConstants;

public class ErrorCodeUtil {
	private static final Map<String, String> ERROR_MESSAGES = new HashMap<>();

	static {
		ERROR_MESSAGES.put(ErrorCodeConstants.UNEXPECTED_ERROR_CODE, MessageConstants.UNEXPECTED_ERROR_MESSAGE);

		// Database
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_CONNECTION_ERROR_CODE, MessageConstants.DB_CONNECTION_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_INSERT_ERROR_CODE, MessageConstants.DB_INSERT_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_FETCH_ERROR_CODE, MessageConstants.DB_FETCH_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_FETCH_ALL_ERROR_CODE, MessageConstants.DB_FETCH_ALL_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_DELETE_ERROR_CODE, MessageConstants.DB_DELETE_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_UPDATE_ERROR_CODE, MessageConstants.DB_UPDATE_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_ROLLBACK_FAIL_ERROR_CODE, MessageConstants.DB_ROLLBACK_FAIL_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_CODE, MessageConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_MESSAGE);

		// Files
		ERROR_MESSAGES.put(ErrorCodeConstants.FILE_NOT_FOUND_ERROR_CODE, MessageConstants.FILE_NOT_FOUND_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.CORRUPTED_FILE_ERROR_CODE, MessageConstants.CORRUPTED_FILE_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.FILE_MOVE_IO_ERROR_CODE, MessageConstants.FILE_MOVE_IO_ERROR_MESSAGE);
		ERROR_MESSAGES.put(ErrorCodeConstants.FILE_READ_IO_ERROR_CODE, MessageConstants.FILE_READ_IO_ERROR_MESSAGE);

		// Folders
		ERROR_MESSAGES.put(ErrorCodeConstants.READ_FILE_LIST_ERROR_CODE, MessageConstants.READ_FILE_LIST_ERROR_MESSAGE);

		// General I/O
		ERROR_MESSAGES.put(ErrorCodeConstants.IO_EXCEPTION_ERROR_CODE, MessageConstants.IO_EXCEPTION_ERROR_MESSAGE);

	}

	public static String getErrorMessage(String errorCode) {
		return ERROR_MESSAGES.getOrDefault(errorCode, "An unexpected error occurred.");
	}
}
