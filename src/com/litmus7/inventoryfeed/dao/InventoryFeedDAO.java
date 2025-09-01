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
import com.litmus7.inventoryfeed.exception.InventoryDAOException;

public class InventoryFeedDAO {

	private static final Logger logger = LogManager.getLogger(InventoryFeedDAO.class);

	public boolean createInventoryRecords(List<InventoryRecord> inventoryRecords, Connection connection)
			throws InventoryDAOException {
		PreparedStatement insertStatement = null;
		try {
			insertStatement = connection.prepareStatement(SqlConstants.INSERT_INVENTORY_RECORD_QUERY);

			for (InventoryRecord inventoryRecord : inventoryRecords) {
				insertStatement.setInt(1, inventoryRecord.getSku());
				insertStatement.setString(2, inventoryRecord.getProductName());
				insertStatement.setInt(3, inventoryRecord.getQuantity());
				insertStatement.setDouble(4, inventoryRecord.getPrice());
				insertStatement.executeUpdate();
			}
			return true;

		} catch (SQLException e) {
			logger.warn("Failed to insert data due to SQLException. Error code: {} ",
				ErrorCodeConstants.DB_SQLEXCEPTION_ERROR_CODE, e);
			throw new InventoryDAOException("Failed to insert records", e, ErrorCodeConstants.DB_INSERT_FAILED_ERROR_CODE);
		} finally {
			if (insertStatement != null) {
				try {
					insertStatement.close();
				} catch (SQLException e) {
					logger.warn("Failed to close preparedStatement resouce. Error code: {} ",
							ErrorCodeConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_CODE, e);
//					throw new InventoryDAOException("Failed to close resource", e,
//							ErrorCodeConstants.DB_CLOSE_RESOURCE_FAIL_ERROR_CODE);
				}
			}
		}
	}

}
