package com.example.machineguard.service.impl;

import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.specialized.BlockBlobClient;
import com.example.machineguard.service.BlobStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

@Service
public class BlobStorageServiceImpl implements BlobStorageService {

	private final BlobServiceClient blobServiceClient;

	@Autowired
	public BlobStorageServiceImpl(BlobServiceClient blobServiceClient) {
		this.blobServiceClient = blobServiceClient;
	}

	@Override
	public void uploadFile(String containerName, String blobName, InputStream data, long length) throws Exception {
		BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
		if (!containerClient.exists()) {
			containerClient.create();
		}
		BlockBlobClient blobClient = containerClient.getBlobClient(blobName).getBlockBlobClient();
		blobClient.upload(data, length, true);
	}

	@Override
	@SuppressWarnings("deprecation")
	public InputStream downloadFile(String containerName, String blobName) throws Exception {
		BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
		BlockBlobClient blobClient = containerClient.getBlobClient(blobName).getBlockBlobClient();
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		blobClient.download(outputStream);
		return new ByteArrayInputStream(outputStream.toByteArray());
	}

	@Override
	public void deleteFile(String containerName, String blobName) {
		BlobClient blobClient = blobServiceClient
				.getBlobContainerClient(containerName)
				.getBlobClient(blobName);
		if (blobClient.exists()) {
			blobClient.delete();
		}
	}
}
