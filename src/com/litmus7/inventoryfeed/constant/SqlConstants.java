package com.litmus7.inventoryfeed.constant;

public class SqlConstants {

	public static final String SKU_COLUMN_NAME = "sku";
	public static final String PRODUCT_NAME_COLUMN_NAME = "product_name";
	public static final String QUANTITY_COLUMN_NAME = "quantity";
	public static final String PRICE_COLUMN_NAME = "price";

	public static final String INSERT_INVENTORY_RECORD_QUERY = "INSERT INTO inventory (" + SKU_COLUMN_NAME + ", "
			+ PRODUCT_NAME_COLUMN_NAME + ", " + QUANTITY_COLUMN_NAME + ", " + PRICE_COLUMN_NAME
			+ ") VALUES (?, ?, ?, ?)";

}
