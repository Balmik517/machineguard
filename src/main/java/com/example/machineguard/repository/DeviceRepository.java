package com.example.machineguard.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.machineguard.entity.Device;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {
    Optional<Device> findByDeviceId(String deviceId);
    Optional<Device> findById(UUID id);
    List<Device> findAllByDeviceIdIn(List<String> deviceIds);
}
