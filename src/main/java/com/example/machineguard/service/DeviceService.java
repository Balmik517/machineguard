package com.example.machineguard.service;

import com.example.machineguard.entity.Device;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface DeviceService {
    Device registerDevice(Device device);
    Optional<Device> getDeviceById(UUID id);
    Optional<Device> getDeviceByDeviceId(String deviceId);
    List<Device> getAllDevices();
    Device updateDevice(UUID id, Device updatedDevice);
    void deleteDevice(UUID id);

    // Additional functionalities
    List<Device> searchDevicesByKeyword(String keyword);
    List<Device> getDevicesByLocation(String location);
    List<Device> getDevicesByModel(String model);
    long countDevices();
    Map<String, Long> countDevicesByLocation();
    String exportDevicesToCSV();
    boolean archiveDevice(UUID id);
    boolean reactivateDevice(UUID id);
    void logDeviceAudit(UUID id, String action);
    List<Device> getArchivedDevices();
    List<Device> getActiveDevices();
    List<Device> bulkRegister(List<Device> devices);
    
    List<Device> getDevicesByIds(List<UUID> ids);
    
    List<Device> getDevicesByDeviceIds(List<String> deviceIds);
    
    Optional<Device> getDeviceByIdAndArchived(UUID id, boolean archived);
  

	boolean isDeviceActive(UUID id);

	List<Device> getDevicesByCriteria(Map<String, Object> criteria);
	
	//blob storage related methods
	String uploadDeviceImage(UUID deviceId, byte[] imageData);

	byte[] downloadDeviceImage(UUID deviceId);

	void deleteDeviceImage(UUID deviceId);

	boolean isDeviceImageExists(UUID deviceId);
	
	
}
