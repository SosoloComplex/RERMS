package com.RERMS.util;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class FileUploadUtil {

    private static final String UPLOAD_DIR = "uploads";

    public static Path getUploadDir() {
        Path dir = Paths.get(UPLOAD_DIR).toAbsolutePath();
        try {
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (Exception e) {
            throw new RuntimeException("Could not create upload directory: " + dir, e);
        }
        return dir;
    }

    public static String saveFile(InputStream inputStream, String originalFileName) {
        try {
            String fileName = UUID.randomUUID() + "_" + originalFileName;
            Path filePath = getUploadDir().resolve(fileName);
            try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
                byte[] bytes = inputStream.readAllBytes();
                fos.write(bytes);
            }
            return "/uploads/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("Failed to save file: " + originalFileName, e);
        }
    }
}
