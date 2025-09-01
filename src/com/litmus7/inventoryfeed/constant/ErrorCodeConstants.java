package com.litmus7.inventoryfeed.constant;

public class ErrorCodeConstants {
	public static final String UNEXPECTED_ERROR_CODE = "ERR-UNEXPECTED";
	
	//Database
	public static final String DB_CONNECTION_ERROR_CODE = "DB-100";
    public static final String DB_INSERT_ERROR_CODE = "DB-200";
    public static final String DB_FETCH_ERROR_CODE = "DB-201";
    public static final String DB_FETCH_ALL_ERROR_CODE = "DB-201";
    public static final String DB_DELETE_ERROR_CODE = "DB-202";
    public static final String DB_UPDATE_ERROR_CODE = "DB-203";
    public static final String DB_ROLLBACK_FAIL_ERROR_CODE = "DB-300";
    public static final String DB_CLOSE_RESOURCE_FAIL_ERROR_CODE = "DB-301";
    
    //Files
    public static final String FILE_NOT_FOUND_ERROR_CODE = "FL-100";
    public static final String CORRUPTED_FILE_ERROR_CODE = "FL-101";

	public static final String FILE_MOVE_IO_ERROR_CODE = "FL-200";
	public static final String FILE_READ_IO_ERROR_CODE = "FL-201";
	
	//Folders
	public static final String READ_FILE_LIST_ERROR_CODE = "DIR-100";

	public static final String IO_EXCEPTION_ERROR_CODE = "IO-100";

	public static final Object DB_SQLEXCEPTION_ERROR_CODE = "SQL-100";
}
