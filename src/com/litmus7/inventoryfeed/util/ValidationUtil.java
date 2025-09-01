package com.litmus7.inventoryfeed.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


public class ValidationUtil {
	
	public static boolean isDirectoryPresent(String folderPath) {
        
		if (folderPath == null || folderPath.trim().isEmpty()) {
            return false;
        }
        
		Path path = Paths.get(folderPath);
        return Files.exists(path) && Files.isDirectory(path);
    }
}
