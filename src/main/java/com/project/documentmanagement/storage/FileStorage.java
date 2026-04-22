package com.project.documentmanagement.storage;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorage {

    String store(MultipartFile file,
                 String employeeId,
                 int version,
                 boolean encrypt);

    byte[] retrieve(String path, boolean encrypted); // ✅ FIXED
}