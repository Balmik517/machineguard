package com.example.machineguard.service;

import java.io.InputStream;

public interface BlobStorageService {
    void uploadFile(String containerName, String blobName, InputStream data, long length) throws Exception;
    InputStream downloadFile(String containerName, String blobName) throws Exception;
    void deleteFile(String containerName, String blobName);
}
