package com.dmcf.deliverysystem.data.delivery;

import com.dmcf.deliverysystem.common.constants.DriverRegion;

import java.time.LocalDateTime;
import java.util.List;

public class DeliveryMetricsResponse {
    private Double metricValue;
    private String metricToTrack;
    private List<Integer> driverIds;
    private List<DriverRegion> region;
    private LocalDateTime fromDate;
    private LocalDateTime toDate;

    public DeliveryMetricsResponse(
            double metricValue,
            String metricToTrack,
            List<Integer> driverIds,
            List<DriverRegion> region,
            LocalDateTime fromDate,
            LocalDateTime toDate
    ) {
        this.metricValue = metricValue;
        this.metricToTrack = metricToTrack;
        this.driverIds = driverIds;
        this.region = region;
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    // Getters and Setters
    public Double getMetricValue() {
        return metricValue;
    }

    public void setMetricValue(Double metricValue) {
        this.metricValue = metricValue;
    }

    public String getMetricToTrack() {
        return metricToTrack;
    }

    public void setMetricToTrack(String metricToTrack) {
        this.metricToTrack = metricToTrack;
    }

    public List<Integer> getDriverIds() {
        return driverIds;
    }

    public void setDriverIds(List<Integer> driverIds) {
        this.driverIds = driverIds;
    }

    public List<DriverRegion> getRegion() {
        return region;
    }

    public void setRegion(List<DriverRegion> region) {
        this.region = region;
    }

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDateTime fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDateTime getToDate() {
        return toDate;
    }

    public void setToDate(LocalDateTime toDate) {
        this.toDate = toDate;
    }
}
