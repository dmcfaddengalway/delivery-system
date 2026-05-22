package com.dmcf.deliverysystem.deliveryEvent.service;

import com.dmcf.deliverysystem.common.constants.Status;

import java.time.LocalDateTime;

public class CreateDeliveryRequest {

    private Long packageId;
    private Integer driverId; // same as the DriverModel, should have used long here for id
    private Status status;
    private LocalDateTime timestamp;

    // Getters and Setters
    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp() {
        this.timestamp = LocalDateTime.now();
    }
}
