package com.example.machineguard.service;

import java.io.IOException;

import com.microsoft.azure.sdk.iot.service.exceptions.IotHubException;
import com.microsoft.azure.sdk.iot.service.registry.Device;

public interface IoTHubService {
   
    Device registerDevice(Device device) throws IOException, IotHubException;

    Device getDevice(String deviceId) throws IOException, IotHubException;

    void deleteDevice(String deviceId) throws IOException, IotHubException;
}
