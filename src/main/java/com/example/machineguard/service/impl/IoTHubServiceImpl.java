package com.example.machineguard.service.impl;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.machineguard.service.IoTHubService;
import com.microsoft.azure.sdk.iot.service.exceptions.IotHubException;
import com.microsoft.azure.sdk.iot.service.registry.Device;
import com.microsoft.azure.sdk.iot.service.registry.DeviceStatus;
import com.microsoft.azure.sdk.iot.service.registry.RegistryClient;
import com.microsoft.azure.sdk.iot.service.twin.DeviceCapabilities;

@Service
public class IoTHubServiceImpl implements IoTHubService {

    private final RegistryClient registryClient;

    @Autowired
    public IoTHubServiceImpl(RegistryClient registryClient) {
        this.registryClient = registryClient;
    }

    @Override
    public Device registerDevice(Device device) throws IOException, IotHubException {
        device.setStatus(DeviceStatus.Enabled);
        DeviceCapabilities caps = new DeviceCapabilities();
        caps.setIotEdge(false);
        device.setCapabilities(caps);
        return registryClient.addDevice(device);
    }

    @Override
    public Device getDevice(String deviceId) throws IOException, IotHubException {
        return registryClient.getDevice(deviceId);
    }

    @Override
    public void deleteDevice(String deviceId) throws IOException, IotHubException {
        Device existing = registryClient.getDevice(deviceId);
        if (existing != null) {
            registryClient.removeDevice(existing);
        }
    }
}
