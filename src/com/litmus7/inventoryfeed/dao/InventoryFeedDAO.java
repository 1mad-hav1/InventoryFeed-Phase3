package com.litmus7.inventoryfeed.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.litmus7.inventoryfeed.constant.ErrorCodeConstants;
import com.litmus7.inventoryfeed.constant.SqlConstants;
import com.litmus7.inventoryfeed.dto.InventoryRecord;
import com.litmus7.inventoryfeed.exception.DatabaseException;
import com.litmus7.inventoryfeed.exception.InventoryDAOException;
import com.litmus7.inventoryfeed.util.DatabaseUtil;

public class InventoryFeedDAO {
	
	private static final Logger logger = LogManager.getLogger(InventoryFeedDAO.class);
	public boolean createInventoryRecords(List<InventoryRecord> inventoryRecords) throws InventoryDAOException {
		Connection connection = null;
		PreparedStatement insertStatement = null;
		try {
			connection = DatabaseUtil.getConnection();
			insertStatement = connection.prepareStatement(SqlConstants.INSERT_INVENTORY_RECORD_QUERY);

			connection.setAutoCommit(false);
			for (InventoryRecord inventoryRecord : inventoryRecords) {
				insertStatement.setInt(1, inventoryRecord.getSku());
				insertStatement.setString(2, inventoryRecord.getProductName());
				insertStatement.setInt(3, inventoryRecord.getQuantity());
				insertStatement.setDouble(4, inventoryRecord.getPrice());
				insertStatement.executeUpdate();
			}
			
			connection.commit();
			return true;
			
		} catch (DatabaseException e) {
			logger.error("Failed to establish database connection. Error Code: {} ", ErrorCodeConstants.DB_CONNECTION_ERROR_CODE, e);
			throw new InventoryDAOException("Failed to establish connection", e, ErrorCodeConstants.DB_CONNECTION_ERROR_CODE);
		} catch (SQLException e) {
			if (connection != null) {
				try {
					logger.warn("Failed to insert data due to SQLException. Error code: {} ", ErrorCodeConstants.DB_SQLEXCEPTION_ERROR_CODE, e);
					connection.rollback();
				} catch (SQLException rollbackEx) {
					logger.warn("Failed to rollback data. Error code: {} ", ErrorCodeConstants.DB_ROLLBACK_FAIL_ERROR_CODE, e);
					throw new InventoryDAOException("Failed to rollback data", e, ErrorCodeConstants.DB_ROLLBACK_FAIL_ERROR_CODE);
				}
			}
			return false;
		} finally {
			if (insertStatement != null) {
	            try {
	                insertStatement.close();
	            } catch (SQLException e) {
	            	logger.warn("Failed to close preparedStatement resouce. Error code: {} ", ErrorCodeConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_CODE, e);
					throw new InventoryDAOException("Failed to close resource", e, ErrorCodeConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_CODE);
	            }
	        }
			
			if (connection != null)
				try {
					connection.setAutoCommit(true);
					connection.close();
				} catch (SQLException e) {
					logger.warn("Failed to close connection resouce. Error code: {} ", ErrorCodeConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_CODE, e);
					throw new InventoryDAOException("Failed to close resource", e, ErrorCodeConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_CODE);
				}
		}
	}

}
