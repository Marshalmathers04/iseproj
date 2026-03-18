package com.virtualbank.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.virtualbank.model.BankData;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class DataStore {
    private static final String FILE_NAME = "data.json";
    private static final String TEMP_FILE_NAME = "data.tmp.json";
    
    private static BankData currentData;
    private static ObjectMapper mapper;

    static {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public static BankData loadData() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            currentData = new BankData();
            return currentData;
        }

        try {
            currentData = mapper.readValue(file, BankData.class);
            return currentData;
        } catch (IOException e) {
            System.err.println("Failed to read JSON data.");
            e.printStackTrace();
            currentData = new BankData();
            return currentData;
        }
    }

    public static void saveData() {
        if (currentData == null) {
            return;
        }

        try {
            Path targetPath = Paths.get(FILE_NAME);
            Path tempPath = Paths.get(TEMP_FILE_NAME);

            mapper.writerWithDefaultPrettyPrinter().writeValue(tempPath.toFile(), currentData);
            Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            System.err.println("Failed to save JSON data.");
            e.printStackTrace();
        }
    }

    public static BankData get() {
        if (currentData == null) {
            loadData();
        }
        return currentData;
    }
}
