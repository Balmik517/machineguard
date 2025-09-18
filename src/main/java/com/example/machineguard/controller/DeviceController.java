package com.example.machineguard.controller;

import com.example.machineguard.entity.Device;
import com.example.machineguard.service.BlobStorageService;
import com.example.machineguard.service.DeviceService;
import com.example.machineguard.service.IoTHubService;
import com.example.machineguard.service.KeyVaultService;
import com.microsoft.azure.sdk.iot.service.exceptions.IotHubException;
import com.microsoft.azure.sdk.iot.service.registry.DeviceStatus;
import com.microsoft.azure.sdk.iot.service.twin.DeviceCapabilities;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

	@Autowired
	private DeviceService deviceService;

	@Autowired
	private IoTHubService ioTHubService;

	@Autowired
	private BlobStorageService blobService;

	@Autowired
	private KeyVaultService keyVaultService;


	@PostMapping("/register")
	public ResponseEntity<?> registerDevice(@RequestBody Device device) {
		Device saved = deviceService.registerDevice(device);
		return ResponseEntity.ok(saved);
	}


	@GetMapping("/{id}")
	public ResponseEntity<Object> getById(@PathVariable UUID id) {
		return deviceService.getDeviceById(id)
				.map(device -> ResponseEntity.ok().body((Object) device))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body((Object) ("Device not found: " + id)));
	}


	@GetMapping
	public ResponseEntity<List<Device>> listAll() {
		return ResponseEntity.ok(deviceService.getAllDevices());
	}


	@PutMapping("/{id}")
	public ResponseEntity<?> update(@PathVariable UUID id,
			@RequestBody Device update) {
		try {
			Device updated = deviceService.updateDevice(id, update);
			return ResponseEntity.ok(updated);
		} catch (RuntimeException ex) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
		}
	}


	@DeleteMapping("/{id}")
	public ResponseEntity<?> delete(@PathVariable UUID id) {
		Optional<Device> d = deviceService.getDeviceById(id);
		if (d.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id);
		}
		String deviceId = d.get().getDeviceId();
		try {
			ioTHubService.deleteDevice(deviceId);
		} catch (IOException|IotHubException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete from IoT Hub: " + e.getMessage());
		}
		deviceService.deleteDevice(id);
		return ResponseEntity.ok("Deleted device: " + id);
	}


	@PostMapping("/{id}/iothub/register")
	public ResponseEntity<?> registerInIoTHub(@PathVariable UUID id) {
		return deviceService.getDeviceById(id)
				.map(d -> {
					try {
						com.microsoft.azure.sdk.iot.service.registry.Device sdkDev =new com.microsoft.azure.sdk.iot.service.registry.Device(d.getDeviceId());
						sdkDev.setStatus(DeviceStatus.Enabled);
						DeviceCapabilities caps = new DeviceCapabilities();
						caps.setIotEdge(false);
						sdkDev.setCapabilities(caps);
						com.microsoft.azure.sdk.iot.service.registry.Device result =ioTHubService.registerDevice(sdkDev);
						return ResponseEntity.ok(result);
					} catch (IOException|IotHubException e) {
						return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("IoT registration failed: " + e.getMessage());
					}
				})
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id));
	}


	@GetMapping("/{id}/iothub")
	public ResponseEntity<?> getFromIoTHub(@PathVariable UUID id) {
		return deviceService.getDeviceById(id)
				.map(d -> {
					try {
						com.microsoft.azure.sdk.iot.service.registry.Device sdkDev = ioTHubService.getDevice(d.getDeviceId());
						return ResponseEntity.ok(sdkDev);
					} catch (IOException|IotHubException e) {
						return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("IoT fetch failed: " + e.getMessage());
					}
				})
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id));
	}


	@DeleteMapping("/{id}/iothub")
	public ResponseEntity<?> deleteFromIoTHub(@PathVariable UUID id) {
		return deviceService.getDeviceById(id)
				.map(d -> {
					try {
						ioTHubService.deleteDevice(d.getDeviceId());
						return ResponseEntity.ok("Deleted from IoT Hub: " + d.getDeviceId());
					} catch (IOException|IotHubException e) {
						return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("IoT deletion failed: " + e.getMessage());
					}
				})
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id));
	}


	@PostMapping("/{id}/blob/upload")
	public ResponseEntity<?> uploadBlob(@PathVariable UUID id, @RequestParam String container, @RequestParam String blobName, @RequestParam("file") MultipartFile file) {
		if (deviceService.getDeviceById(id).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id);
		}
		try (InputStream is = file.getInputStream()) {
			blobService.uploadFile(container, blobName, is, file.getSize());
			return ResponseEntity.ok("Blob uploaded: " + blobName);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Blob upload failed: " + e.getMessage());
		}
	}


	@GetMapping("/{id}/blob/download")
	public ResponseEntity<?> downloadBlob(@PathVariable UUID id, @RequestParam String container, @RequestParam String blobName) {
		if (deviceService.getDeviceById(id).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id);
		}
		try {
			InputStream is = blobService.downloadFile(container, blobName);
			InputStreamResource res = new InputStreamResource(is);
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + blobName + "\"")
					.contentType(MediaType.APPLICATION_OCTET_STREAM)
					.body(res);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Blob download failed: " + e.getMessage());
		}
	}

	@DeleteMapping("/{id}/blob")
	public ResponseEntity<?> deleteBlob(@PathVariable UUID id, @RequestParam String container, @RequestParam String blobName) {
		if (deviceService.getDeviceById(id).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id);
		}
		blobService.deleteFile(container, blobName);
		return ResponseEntity.ok("Blob deleted: " + blobName);
	}


	@GetMapping("/secrets/{name}")
	public ResponseEntity<?> getSecret(@PathVariable String name) {
		try {
			String value = keyVaultService.getSecret(name);
			return ResponseEntity.ok(Map.of("secretName", name, "value", value));
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Secret fetch failed: " + e.getMessage());
		}
	}

	@GetMapping("/status")
	public ResponseEntity<?> appStatus() {
		long count = deviceService.getAllDevices().size();
		return ResponseEntity.ok(Map.of("app", "MachineGuard", "timestamp",   Instant.now().toString(), "deviceCount", count));
	}

	@PostMapping("/{id}/simulate")
	public ResponseEntity<Object> simulate(@PathVariable UUID id) {
		return deviceService.getDeviceById(id)
				.map(d -> {
					Map<String, Object> sim = new HashMap<>();
					sim.put("deviceId",   d.getDeviceId());
					sim.put("temperature", 20 + new Random().nextDouble() * 10);
					sim.put("vibration",   new Random().nextDouble() * 5);
					sim.put("timestamp",   Instant.now());
					return ResponseEntity.ok().body((Object) sim);
				})
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body((Object) ("Device not found: " + id)));
	}

	
	@GetMapping("/archived")
	public ResponseEntity<List<Device>> getArchivedDevices() {
		return ResponseEntity.ok(deviceService.getArchivedDevices());
	}

	
	@GetMapping("/active")
	public ResponseEntity<List<Device>> getActiveDevices() {
		return ResponseEntity.ok(deviceService.getActiveDevices());
	}

	
	@PutMapping("/{id}/archive")
	public ResponseEntity<?> archiveDevice(@PathVariable UUID id) {
		boolean result = deviceService.archiveDevice(id);
		return result
				? ResponseEntity.ok("Device archived: " + id)
						: ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found or failed to archive: " + id);
	}

	
	@PutMapping("/{id}/reactivate")
	public ResponseEntity<?> reactivateDevice(@PathVariable UUID id) {
		boolean result = deviceService.reactivateDevice(id);
		return result
				? ResponseEntity.ok("Device reactivated: " + id)
						: ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found or failed to reactivate: " + id);
	}

	
	@GetMapping("/search")
	public ResponseEntity<List<Device>> searchDevices(@RequestParam String keyword) {
		return ResponseEntity.ok(deviceService.searchDevicesByKeyword(keyword));
	}

	
	@GetMapping("/stats/location")
	public ResponseEntity<Map<String, Long>> statsByLocation() {
		return ResponseEntity.ok(deviceService.countDevicesByLocation());
	}

	
	@GetMapping("/export/csv")
	public ResponseEntity<?> exportDevicesToCSV() {
		String csv = deviceService.exportDevicesToCSV();
		return ResponseEntity.ok()
				.contentType(MediaType.TEXT_PLAIN)
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=devices.csv")
				.body(csv);
	}

	
	@PostMapping("/bulk-register")
	public ResponseEntity<List<Device>> bulkRegister(@RequestBody List<Device> devices) {
		return ResponseEntity.ok(deviceService.bulkRegister(devices));
	}
	
	
	@GetMapping("/by-ids")
	public ResponseEntity<List<Device>> getDevicesByIds(@RequestParam List<UUID> ids) {
		List<Device> devices = deviceService.getDevicesByIds(ids);
		if (devices.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
		}
		return ResponseEntity.ok(devices);
	}
	
	@GetMapping("/by-device-ids")
	public ResponseEntity<List<Device>> getDevicesByDeviceIds(@RequestParam List<String> deviceIds) {
		List<Device> devices = deviceService.getDevicesByDeviceIds(deviceIds);
		if (devices.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
		}
		return ResponseEntity.ok(devices);
	}
	
	@GetMapping("/{id}/archived")
	public ResponseEntity<?> getDeviceByIdAndArchived(@PathVariable UUID id, @RequestParam boolean archived) {
		return deviceService.getDeviceByIdAndArchived(id, archived)
				.map(device -> ResponseEntity.ok().body((Object) device)).orElseGet(
						() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body((Object) ("Device not found: " + id)));
	}
	
	@GetMapping("/{id}/active")
	public ResponseEntity<Boolean> isDeviceActive(@PathVariable UUID id) {
		boolean active = deviceService.isDeviceActive(id);
		return ResponseEntity.ok(active);
	}
	
	@GetMapping("/by-criteria")
	public ResponseEntity<List<Device>> getDevicesByCriteria(@RequestParam Map<String, Object> criteria) {
		List<Device> devices = deviceService.getDevicesByCriteria(criteria);
		if (devices.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Collections.emptyList());
		}
		return ResponseEntity.ok(devices);
	}
	
	@PostMapping("/{id}/image/upload")
	public ResponseEntity<?> uploadDeviceImage(@PathVariable UUID id, @RequestParam("file") MultipartFile file) {
		if (deviceService.getDeviceById(id).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id);
		}
		try {
			byte[] imageData = file.getBytes();
			String imageUrl = deviceService.uploadDeviceImage(id, imageData);
			return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Image upload failed: " + e.getMessage());
		}
	}
	
	@GetMapping("/{id}/image/download")
	public ResponseEntity<?> downloadDeviceImage(@PathVariable UUID id) {
		if (deviceService.getDeviceById(id).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id);
		}
		try {
			byte[] imageData = deviceService.downloadDeviceImage(id);
			if (imageData == null || imageData.length == 0) {
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No image found for device: " + id);
			}
			InputStreamResource resource = new InputStreamResource(new ByteArrayInputStream(imageData));
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=device-image-" + id + ".jpg")
					.contentType(MediaType.IMAGE_JPEG).body(resource);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Image download failed: " + e.getMessage());
		}
	}
	

	@DeleteMapping("/{id}/image")
	public ResponseEntity<?> deleteDeviceImage(@PathVariable UUID id) {
		if (deviceService.getDeviceById(id).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Device not found: " + id);
		}
		try {
			deviceService.deleteDeviceImage(id);
			return ResponseEntity.ok("Device image deleted successfully for device ID: " + id);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Image deletion failed: " + e.getMessage());
		}
	}

}
