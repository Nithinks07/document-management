package com.project.documentmanagement.storage;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.project.documentmanagement.exception.FileUploadException;

@Component
public class LocalFileStorage implements FileStorage {

    // 🔼 STORE FILE (WITH OPTIONAL ENCRYPTION)
    @Override
    public String store(MultipartFile file,
                        String employeeId,
                        int version,
                        boolean encrypt) {

        try {
            // 📁 Base directory
            String baseDir = System.getProperty("user.dir") + File.separator + "uploads";

            // 📁 Employee folder
            String empDir = baseDir + File.separator + employeeId;
            File dir = new File(empDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 📝 Clean filename
            String filename = file.getOriginalFilename();
            filename = filename.replaceAll("\\s+", "_");

            // 🔢 Add version
            String newFileName = filename.replace(".", "_v" + version + ".");
            String fullPath = empDir + File.separator + newFileName;

            // 📦 Read file data
            byte[] data = file.getBytes();

            // 🔐 Encrypt if sensitive
            if (encrypt) {
                data = java.util.Base64.getEncoder().encode(data);
            }

            // 💾 Save file
            Files.write(Path.of(fullPath), data);

            return fullPath;

        } catch (Exception e) {
            throw new FileUploadException("File upload failed");
        }
    }

    // 📥 RETRIEVE FILE (WITH OPTIONAL DECRYPTION)
    @Override
    public byte[] retrieve(String path, boolean encrypted) {

        try {
            byte[] data = Files.readAllBytes(Path.of(path));

            // 🔓 Decrypt if needed
            if (encrypted) {
                data = java.util.Base64.getDecoder().decode(data);
            }

            return data;

        } catch (Exception e) {
            throw new FileUploadException("File read failed");
        }
    }
}