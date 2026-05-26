package com.dmcf.deliverysystem.deliveryEvent.controller;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.common.util.CollectionUtils;
import com.dmcf.deliverysystem.data.delivery.DeliveryEventQuery;
import com.dmcf.deliverysystem.deliveryEvent.entity.DeliveryEvent;
import com.dmcf.deliverysystem.deliveryEvent.service.DeliveryEventService;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api")
class DeliveryAnalyticsController {
    // Example queries to plan for:
        // All deliveries by driver 7
        // All deliveries by driver 7 in the north
        // All deliveries by driver 7 between May 1 and May 31
        // All deliveries by driver 7 in the north between May 1 and May 31
        // All deliveries in the north between May 1 and May 31
        // All deliveries between May 1 and May 31
        // and other permutations...

    // Model this after delivery events since we are going to use some elements there
    private final DeliveryEventService deliveryEventService;
    private final DeliveryEventQuery.Builder queryBuilder = new DeliveryEventQuery.Builder();

    public DeliveryAnalyticsController(DeliveryEventService deliveryEventService) {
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
    // eg. can have any of the params and not the rest of them
    // Validation ref: https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/format/annotation/DateTimeFormat.html
    @GetMapping("/analytics")
    public ResponseEntity<List<DeliveryEvent>> getDeliveryData(
            @RequestParam(required = false) @Min(1) List<Integer> driverIds,
            @RequestParam(required = false) List<String> regions,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime toDate
    ) {
        // TODO: have to validate queryParams (toDate no longer than a month out)

        List<DriverRegion> regionEnumValues = CollectionUtils.convertStringToDriverRegions(regions);

        // Note, I used builder here but not in Driver as I wrote Driver first
        // I wanted to show iteration and improvement
        DeliveryEventQuery analyticsQuery = queryBuilder
                .driverIds(driverIds)
                .regions(regionEnumValues)
                .fromDate(fromDate)
                .toDate(toDate)
                .build();

        List<DeliveryEvent> deliveryEventData = deliveryEventService.getAnalytics(analyticsQuery);

        return ResponseEntity.status(OK).body(deliveryEventData);

        // what if both filters
        // scrapped this as I knew if i expanded this with toDate and fromDate
        // this would be too expressive and long, so I decided to use builder
//        if (driverIds != null && !driverIds.isEmpty() && regions != null && !regions.isEmpty()) {
//            return this.deliveryEventService.findByDriverIdsAndRegions(driverIds, regions);
//        }
//
//        if (driverIds != null && !driverIds.isEmpty()) {
//            return this.deliveryEventService.findByDriverIds(driverIds);
//        }
//
//        if (regions != null && !regions.isEmpty()) {
//            return this.deliveryEventService.findByRegions(regions);
//        }
    }

    // Will make it its own controller
//    @GetMapping("/metrics")
//    public ResponseEntity<Integer> getMetrics() {
//        @RequestParam(required = false)
//    }
}
