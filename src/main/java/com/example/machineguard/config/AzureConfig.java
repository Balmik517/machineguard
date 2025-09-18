package com.example.machineguard.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.azure.core.credential.TokenCredential;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.security.keyvault.secrets.SecretClient;
import com.azure.security.keyvault.secrets.SecretClientBuilder;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.microsoft.azure.sdk.iot.service.registry.RegistryClient;

@Configuration
public class AzureConfig {
	
	String userName ="balmik_pra@hcl.com";
	String password = "balmik123";

	@Value("${azure.iot.hub.connection-string}")
	private String iotHubConnectionString;

	@Value("${azure.storage.blob.connection-string}")
	private String blobConnectionString;

	@Value("${azure.keyvault.url}")
	private String keyVaultUrl;

	@Value("${azure.access-token}") 
	private String accessToken;

	@Bean
	public RegistryClient registryClient() {
		return new RegistryClient(iotHubConnectionString);
	}

	@Bean
	public BlobServiceClient blobServiceClient() {
		return new BlobServiceClientBuilder()
				.connectionString(blobConnectionString)
				.buildClient();
	}

	@Bean
	public SecretClient secretClient() {
		TokenCredential credential = new DefaultAzureCredentialBuilder().build();
		return new SecretClientBuilder()
				.vaultUrl(keyVaultUrl)
				.credential(credential)
				.buildClient();
	}

}
