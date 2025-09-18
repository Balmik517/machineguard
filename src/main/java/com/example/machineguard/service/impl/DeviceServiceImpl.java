package com.example.machineguard.service.impl;

import com.example.machineguard.entity.Device;
import com.example.machineguard.repository.DeviceRepository;
import com.example.machineguard.service.BlobStorageService;
import com.example.machineguard.service.DeviceService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl implements DeviceService {

	@Autowired
	private DeviceRepository deviceRepository;
	
	@Autowired
	private BlobStorageService blobStorageService;

	@Override
	public Device registerDevice(Device device) {
		device.setArchived(false);
		logDeviceAudit(device.getId(), "REGISTERED");
		return deviceRepository.save(device);
	}

	@Override
	public Optional<Device> getDeviceById(UUID id) {
		return deviceRepository.findById(id);
	}

	@Override
	public Optional<Device> getDeviceByDeviceId(String deviceId) {
		return deviceRepository.findByDeviceId(deviceId);
	}

	@Override
	public List<Device> getAllDevices() {
		return deviceRepository.findAll();
	}

	@Override
	public Device updateDevice(UUID id, Device updatedDevice) {
		return deviceRepository.findById(id).map(existingDevice -> {
			existingDevice.setDeviceId(updatedDevice.getDeviceId());
			existingDevice.setName(updatedDevice.getName());
			existingDevice.setModel(updatedDevice.getModel());
			existingDevice.setLocation(updatedDevice.getLocation());
			logDeviceAudit(id, "UPDATED");
			return deviceRepository.save(existingDevice);
		}).orElseThrow(() -> new RuntimeException("Device not found with id: " + id));
	}

	@Override
	public void deleteDevice(UUID id) {
		logDeviceAudit(id, "HARD_DELETED");
		deviceRepository.deleteById(id);
	}

	@Override
	public List<Device> searchDevicesByKeyword(String keyword) {
		return deviceRepository.findAll().stream()
				.filter(d -> d.getDeviceId().toLowerCase().contains(keyword.toLowerCase()) ||
						d.getName().toLowerCase().contains(keyword.toLowerCase()) ||
						d.getModel().toLowerCase().contains(keyword.toLowerCase()) ||
						d.getLocation().toLowerCase().contains(keyword.toLowerCase()))
				.collect(Collectors.toList());
	}

	@Override
	public List<Device> getDevicesByLocation(String location) {
		return deviceRepository.findAll().stream()
				.filter(d -> location.equalsIgnoreCase(d.getLocation()))
				.collect(Collectors.toList());
	}

	@Override
	public List<Device> getDevicesByModel(String model) {
		return deviceRepository.findAll().stream()
				.filter(d -> model.equalsIgnoreCase(d.getModel()))
				.collect(Collectors.toList());
	}

	@Override
	public long countDevices() {
		return deviceRepository.count();
	}

	@Override
	public Map<String, Long> countDevicesByLocation() {
		return deviceRepository.findAll().stream()
				.collect(Collectors.groupingBy(Device::getLocation, Collectors.counting()));
	}

	@Override
	public String exportDevicesToCSV() {
		StringBuilder sb = new StringBuilder();
		sb.append("DeviceID,Name,Model,Location\n");
		deviceRepository.findAll().forEach(d -> {
			sb.append(d.getDeviceId()).append(",");
			sb.append(d.getName()).append(",");
			sb.append(d.getModel()).append(",");
			sb.append(d.getLocation()).append("\n");
		});
		return sb.toString();
	}

	@Override
	public boolean archiveDevice(UUID id) {
		return deviceRepository.findById(id).map(device -> {
			device.setArchived(true);
			logDeviceAudit(id, "ARCHIVED");
			deviceRepository.save(device);
			return true;
		}).orElse(false);
	}

	@Override
	public boolean reactivateDevice(UUID id) {
		return deviceRepository.findById(id).map(device -> {
			device.setArchived(false);
			logDeviceAudit(id, "REACTIVATED");
			deviceRepository.save(device);
			return true;
		}).orElse(false);
	}

	@Override
	public void logDeviceAudit(UUID id, String action) {
		System.out.printf("AUDIT LOG -- Device ID: %s, Action: %s, Timestamp: %s%n",
				id, action, new Date());
	}

	@Override
	public List<Device> getArchivedDevices() {
		return deviceRepository.findAll().stream()
				.filter(Device::isArchived)
				.collect(Collectors.toList());
	}

	@Override
	public List<Device> getActiveDevices() {
		return deviceRepository.findAll().stream()
				.filter(d -> !d.isArchived())
				.collect(Collectors.toList());
	}

	@Override
	public List<Device> bulkRegister(List<Device> devices) {
		devices.forEach(d -> {
			d.setArchived(false);
			logDeviceAudit(d.getId(), "BULK_REGISTERED");
		});
		return deviceRepository.saveAll(devices);
	}

	@Override
	public List<Device> getDevicesByIds(List<UUID> ids) {
		if (ids == null || ids.isEmpty()) {
			return Collections.emptyList();
		}
		return deviceRepository.findAllById(ids).stream().filter(d -> !d.isArchived()).collect(Collectors.toList());
	}
	
	@Override
	public List<Device> getDevicesByDeviceIds(List<String> deviceIds) {
		if (deviceIds == null || deviceIds.isEmpty()) {
			return Collections.emptyList();
		}
		return deviceRepository.findAllByDeviceIdIn(deviceIds).stream().filter(d -> !d.isArchived())
				.collect(Collectors.toList());
	}
	
	@Override
	public Optional<Device> getDeviceByIdAndArchived(UUID id, boolean archived) {
        return deviceRepository.findById(id).filter(d -> d.isArchived() == archived);
	}
	
	
	@Override
	public boolean isDeviceActive(UUID id) {
		return deviceRepository.findById(id).map(Device::isArchived).orElse(false) == false;
	}
	
	@Override
	public List<Device> getDevicesByCriteria(Map<String, Object> criteria) {
		/*This method can be implemented based on specific criteria
		 For now, returning all devices as a placeholder*/
		return deviceRepository.findAll().stream().filter(d -> criteria.entrySet().stream().allMatch(entry -> {
			switch (entry.getKey()) {
			case "deviceId":
				return d.getDeviceId().equalsIgnoreCase((String) entry.getValue());
			case "name":
				return d.getName().equalsIgnoreCase((String) entry.getValue());
			case "model":
				return d.getModel().equalsIgnoreCase((String) entry.getValue());
			case "location":
				return d.getLocation().equalsIgnoreCase((String) entry.getValue());
			default:
				return true;
			}
		})).collect(Collectors.toList());
	}
	
	@Override
	public String uploadDeviceImage(UUID deviceId, byte[] imageData) {
		// Placeholder for blob storage upload logic
		if (imageData == null || imageData.length == 0) {
			throw new IllegalArgumentException("Image data cannot be null or empty");
		}
		
		// Assuming a blob storage service is available
		try {
			blobStorageService.uploadFile("device-images", deviceId.toString() + ".jpg", new ByteArrayInputStream(imageData), imageData.length);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		logDeviceAudit(deviceId, "IMAGE_UPLOADED");
		return "Image uploaded successfully for device ID: " + deviceId;
	}
	
	@Override
	public byte[] downloadDeviceImage(UUID deviceId) {
		// Placeholder for blob storage download logic
		try {
			InputStream inputStream = blobStorageService.downloadFile("device-images", deviceId.toString() + ".jpg");
			return inputStream.readAllBytes();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
	
	@Override
	public void deleteDeviceImage(UUID deviceId) {
		// Placeholder for blob storage delete logic
		try {
			blobStorageService.deleteFile("device-images", deviceId.toString() + ".jpg");
			logDeviceAudit(deviceId, "IMAGE_DELETED");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public boolean isDeviceImageExists(UUID deviceId) {
		// Placeholder for blob storage existence check logic
		try {
			return blobStorageService.downloadFile("device-images", deviceId.toString() + ".jpg") != null;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
	
	

}
