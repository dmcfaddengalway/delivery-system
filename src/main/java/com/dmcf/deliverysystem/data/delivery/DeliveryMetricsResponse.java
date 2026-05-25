package com.dmcf.deliverysystem.data.delivery;

import com.dmcf.deliverysystem.common.constants.DriverRegion;

import java.util.List;

public class DeliveryMetricsResponse {
    private List<Integer> driverIds;
    private List<DriverRegion> region;
    private Long totalNumOfDeliveries;
    private Long totalDelivered;
    private Long totalFailed;

    public DeliveryMetricsResponse(
            List<Integer> driverIds,
            List<DriverRegion> region,
            Long totalNumOfDeliveries,
            Long totalDelivered,
            Long totalFailed
    ) {
        this.driverIds = driverIds;
        this.region = region;
        this.totalNumOfDeliveries = totalNumOfDeliveries;
        this.totalDelivered = totalDelivered;
        this.totalFailed = totalFailed;
    }

    // Getters and Setters
    public List<Integer> getDriverId() {
        return driverIds;
    }

    public void setDriverId(List<Integer> driverIds) {
        this.driverIds = driverIds;
    }

    public List<DriverRegion> getRegion() {
        return region;
    }

    public void setRegion(List<DriverRegion> region) {
        this.region = region;
    }

    public Long getTotalNumOfDeliveries() {
        return totalNumOfDeliveries;
    }

    public void setTotalNumOfDeliveries(Long totalNumOfDeliveries) {
        this.totalNumOfDeliveries = totalNumOfDeliveries;
    }

    public Long getTotalDelivered() {
        return totalDelivered;
    }

    public void setTotalDelivered(Long totalDelivered) {
        this.totalDelivered = totalDelivered;
    }

    public Long getTotalFailed() {
        return totalFailed;
    }

    public void setTotalFailed(Long totalFailed) {
        this.totalFailed = totalFailed;
    }
}
