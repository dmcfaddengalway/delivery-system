package com.dmcf.deliverysystem.data.delivery;

import com.dmcf.deliverysystem.common.constants.DriverRegion;

import java.time.LocalDateTime;
import java.util.List;

// Ref: https://www.baeldung.com/java-builder-pattern
public class DeliveryEventQuery {
    private List<Integer> driverIds;
    private List<DriverRegion> regions;
    private String metricToTrack;
    private LocalDateTime fromDate;
    private LocalDateTime toDate;

    public static class Builder {
        private List<Integer> driverIds;
        private List<DriverRegion> regions;
        private String metricToTrack;
        private LocalDateTime fromDate;
        private LocalDateTime toDate;

        public Builder driverIds(List<Integer> driverIds) {
            this.driverIds = driverIds;
            return this;
        }

        public Builder regions(List<DriverRegion> regions) {
            this.regions = regions;
            return this;
        }

        public Builder metricToTrack(String metricToTrack) {
            this.metricToTrack = metricToTrack;
            return this;
        }

        public Builder fromDate(LocalDateTime fromDate) {
            this.fromDate = fromDate;
            return this;
        }

        public Builder toDate(LocalDateTime toDate) {
            this.toDate = toDate;
            return this;
        }

        public DeliveryEventQuery build() {
            DeliveryEventQuery deliveryEventQuery = new DeliveryEventQuery();
            deliveryEventQuery.driverIds = driverIds;
            deliveryEventQuery.regions = regions;
            deliveryEventQuery.metricToTrack = metricToTrack;
            deliveryEventQuery.fromDate = fromDate;
            deliveryEventQuery.toDate = toDate;

            return deliveryEventQuery;
        }
    }

    public List<Integer> getDriverIds() {
        return driverIds;
    }

    public void setDriverIds(List<Integer> driverIds) {
        this.driverIds = driverIds;
    }

    public List<DriverRegion> getRegions() {
        return regions;
    }

    public void setRegions(List<DriverRegion> regions) {
        this.regions = regions;
    }

    public String getMetrickToTrck() {
        return metricToTrack;
    }

    public void setMetricToTrack(String metricToTrack) {
        this.metricToTrack = metricToTrack;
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
