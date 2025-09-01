package com.litmus7.inventoryfeed.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import com.litmus7.inventoryfeed.dto.Response;
import com.litmus7.inventoryfeed.controller.InventoryFeedController;

public class InventoryFeedApp {

	private static final InventoryFeedController inventoryFeedController = new InventoryFeedController();
	public static void main(String[] args) {
		
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		System.out.println("Enter folder name:");
		try {
			String inputFolderName = br.readLine();
			Response<Void> response = inventoryFeedController.processInventoryFolder(inputFolderName);
			System.out.println(response.getMessage());
		} catch (IOException e) {
			System.out.println("Error reading input");
		}
	}

}
