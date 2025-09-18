package com.example.machineguard.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.machineguard.entity.Telemetry;

@Repository
public interface TelemetryRepository extends JpaRepository<Telemetry, UUID> {
	List<Telemetry> findByDeviceIdOrderByTimestampDesc(UUID deviceId);
}
