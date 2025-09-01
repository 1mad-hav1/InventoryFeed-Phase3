package com.litmus7.inventoryfeed.dto;

public class InventoryRecord {
	
	private int sku, quantity;
	String productName;
	double price;
	
	public InventoryRecord(int sku, int quantity, String productName, double price) {
		super();
		this.sku = sku;
		this.quantity = quantity;
		this.productName = productName;
		this.price = price;
	}
	
	public int getSku() {
		return sku;
	}
	public void setSku(int sku) {
		this.sku = sku;
	}
	
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	
	public double getPrice() {
		return price;
	}
	public void setPrice(double price) {
		this.price = price;
	}
	
}
