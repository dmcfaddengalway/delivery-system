package com.dmcf.deliverysystem.deliveryEvent.controller;

import com.dmcf.deliverysystem.deliveryEvent.model.DeliveryEvent;
import com.dmcf.deliverysystem.deliveryEvent.service.DeliveryEventService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
class AnalyticsController {
    // Example queries to plan for:
        // All deliveries by driver 7
        // All deliveries by driver 7 in the north
        // Stats:
            // Number of deliveries by driver 7 within time interval
            // Number of deliveries by driver 7 with STATUS.FAILED / number of deliveries total
            // Number of deliveries by driver 7 with STATUS.DELIVERED / number of deliveries total

    // Model this after delivery events since we are going to use some elements there
    private final DeliveryEventService deliveryEventService;

    public AnalyticsController(DeliveryEventService deliveryEventService) {
        this.deliveryEventService = deliveryEventService;
    }

    // Pass 1: just by driverId
    // Pass 2: add queryParam to filter by region (all drivers case)
        //    @GetMapping("/analytics/{driverId}")
        //    public List<DeliveryEvent> getDeliveryByDriverId(
        //            @PathVariable Integer driverId
        //    ) {
        //        // originally 1 param, had to add 2nd in pass 2 for the region
        //        return this.deliveryEventService.findByDriverId(driverId);
        //    }
        //
        //    @GetMapping("/analytics/{driverId}")
        //    public List<DeliveryEvent> getDeliveryByRegion(
        //            @RequestParam Region region
        //    ) {
        //        // originally 1 param, had to add 2nd in pass 2 for the region
        //        return this.deliveryEventService.findByRegion(region.toString());
        //    }

    // Pass 3: realised they should all be queryParams as it says SHOULD over MUST
    // having driverId mandatory but region doesnt really work
    @GetMapping("/analytics")
    public List<DeliveryEvent> getAllDeliveries(
            @RequestParam(required = false) List<Integer> driverIds,
            @RequestParam(required = false) List<String> regions
    ) {
        System.out.println(driverIds);
        System.out.println(regions);

        // what if both filters
        if (driverIds != null && !driverIds.isEmpty() && regions != null && !regions.isEmpty()) {
            return this.deliveryEventService.findByDriverIdsAndRegions(driverIds, regions);
        }

        if (driverIds != null && !driverIds.isEmpty()) {
            return this.deliveryEventService.findByDriverIds(driverIds);
        }

        if (regions != null && !regions.isEmpty()) {
            return this.deliveryEventService.findByRegions(regions);
        }

        // 2 options:
        // 1) Return every event if no filters
        return deliveryEventService.findAll();
        // 2) Return empty array
        // return new ArrayList<>();
    }
}
