package com.app.demo.services;

import org.springframework.ai.document.Document;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {
    public void uploadFile(MultipartFile file);
}
