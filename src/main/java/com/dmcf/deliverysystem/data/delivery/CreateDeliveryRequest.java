package com.dmcf.deliverysystem.data.delivery;

import com.dmcf.deliverysystem.common.constants.Status;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public class CreateDeliveryRequest {

    @NotNull(message = "Must identify packageId")
    @Positive(message = "Must be positive")
    private Long packageId;

    @NotNull(message = "Must identify driver by ID")
    @Positive(message = "Must be positive")
    private Integer driverId; // same as the DriverModel, should have used UUID here for id

    @NotNull(message = "Status is required")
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
