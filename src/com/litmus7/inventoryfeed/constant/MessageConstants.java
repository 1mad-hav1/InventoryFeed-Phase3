package com.litmus7.inventoryfeed.constant;

public class MessageConstants {
	
	public static final String UNEXPECTED_ERROR_MESSAGE = "An unexpected error occurred. Please try again later.";

	// Database
	public static final String DB_CONNECTION_ERROR_MESSAGE = "Unable to connect to the database. Please try again later.";
	public static final String DB_INSERT_ERROR_MESSAGE = "Failed to save the information. Please try again.";
	public static final String DB_FETCH_ERROR_MESSAGE = "Unable to retrieve the requested data. Please try again.";
	public static final String DB_FETCH_ALL_ERROR_MESSAGE = "Unable to retrieve the records. Please try again.";
	public static final String DB_DELETE_ERROR_MESSAGE = "Unable to delete the record. Please try again.";
	public static final String DB_UPDATE_ERROR_MESSAGE = "Unable to update the information. Please try again.";
	public static final String DB_ROLLBACK_FAIL_ERROR_MESSAGE = "A system error occurred while reverting changes. Please contact support.";
	public static final String DB_CLOSE_RESOURCE_FAIL_ERROR_MESSAGE = "A system error occurred while closing resources. Please contact support.";

	// Files
	public static final String FILE_NOT_FOUND_ERROR_MESSAGE = "The specified file could not be found. Please check and try again.";
	public static final String CORRUPTED_FILE_ERROR_MESSAGE = "The file appears to be corrupted or invalid.";
	public static final String FILE_MOVE_IO_ERROR_MESSAGE = "There was a problem moving the file. Please try again.";
	public static final String FILE_READ_IO_ERROR_MESSAGE = "There was a problem reading the file. Please try again.";

	// Folders
	public static final String READ_FILE_LIST_ERROR_MESSAGE = "Unable to read the contents of the folder. Please check and try again.";

	// General I/O
	public static final String IO_EXCEPTION_ERROR_MESSAGE = "An input/output error occurred. Please try again.";

}
