package com.dmcf.deliverysystem.deliveryEvent.model;

import com.dmcf.deliverysystem.common.constants.Status;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_events")
public class DeliveryEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "correlation_id")
    private Long correlationId;

    @Column(name = "package_id")
    private Long packageId;

    @Column(name = "driver_id")
    private Integer driverId;

    @Column(name = "status")
    private Status status;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    public DeliveryEvent(Long packageId, Integer driverId, Status status, LocalDateTime timestamp) {
        this.packageId = packageId;
        this.driverId = driverId;
        this.status = status;
        this.timestamp = timestamp;
    }

    public DeliveryEvent() {
    }

    @Override
    public String toString() {
        return "CorrelationID: " + correlationId + "\n"
            + "PackageID: " + packageId + "\n"
            + "DriverID: " + driverId + "\n"
            + "Status: " + status + "\n"
            + "Timestamp: " + timestamp;
    }

    // Getters and Setters

    public Long getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(Long correlationId) {
        this.correlationId = correlationId;
    }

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

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
