package com.litmus7.inventoryfeed.exception;

public class InventoryDAOException extends Exception {

	private String errorCode;

	public InventoryDAOException(String message, Throwable cause, String errorCode) {
		super(message, cause);
		this.errorCode = errorCode;
	}

	public InventoryDAOException(String message, String errorCode) {
		super(message);
		this.errorCode = errorCode;
	}
	
	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

}
