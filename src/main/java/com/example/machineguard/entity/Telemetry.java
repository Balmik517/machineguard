package com.example.machineguard.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Telemetry {

	@Id
	@GeneratedValue
	private UUID id;
	
	@ManyToOne(optional = false)
	@JoinColumn(name = "device_id")
	private Device device;
	
	private Instant timestamp;
	private double temperature;
	private double vibration;
	
	public UUID getId() {
		return id;
	}
	public void setId(UUID id) {
		this.id = id;
	}
	public Device getDevice() {
		return device;
	}
	public void setDevice(Device device) {
		this.device = device;
	}
	public Instant getTimestamp() {
		return timestamp;
	}
	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}
	public double getTemperature() {
		return temperature;
	}
	public void setTemperature(double temperature) {
		this.temperature = temperature;
	}
	public double getVibration() {
		return vibration;
	}
	public void setVibration(double vibration) {
		this.vibration = vibration;
	}
}
