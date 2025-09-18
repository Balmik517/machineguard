package com.example.machineguard.service.impl;

import com.azure.security.keyvault.secrets.SecretClient;
import com.example.machineguard.service.KeyVaultService;
import org.springframework.stereotype.Service;

@Service
public class KeyVaultServiceImpl implements KeyVaultService {

    private final SecretClient secretClient;

    public KeyVaultServiceImpl(SecretClient secretClient) {
        this.secretClient = secretClient;
    }

    @Override
    public String getSecret(String secretName) {
        return secretClient.getSecret(secretName).getValue();
    }
}
