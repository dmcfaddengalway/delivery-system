package com.dmcf.deliverysystem.deliveryEvent.controller;

import com.dmcf.deliverysystem.data.delivery.DeliveryMetricsResponse;
import com.dmcf.deliverysystem.deliveryEvent.service.DeliveryEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/metrics")
public class DeliveryMetricsController {
    // Metrics:
        // Number of deliveries by driver 7 within a date interval
        // Number of deliveries by driver 7 with STATUS.FAILED within a date interval
        // Number of deliveries with STATUS.RETURNED within a date interval
        // Number of deliveries in the North
        // Number of deliveries by driver 7 with STATUS.FAILED / number of deliveries total
        // Number of deliveries by driver 7 with STATUS.DELIVERED / number of deliveries total
        // and other permutations...

    private DeliveryEventService deliveryEventService;

    public DeliveryMetricsController(DeliveryEventService deliveryEventService) {
        this.deliveryEventService = deliveryEventService;
    }

    // Following same pattern as in analytics, you may not want to query based on all
    // the params but only some. Drill into just one driver, or just specific days
    @GetMapping
    public ResponseEntity getDeliveryMetrics(
            @RequestParam(required = false) List<Integer> driverIds,
            @RequestParam(required = false) List<String> regions,
            @RequestParam(required = false) LocalDateTime fromDate,
            @RequestParam(required = false) LocalDateTime toDate
    ) {
        if (driverIds != null && !driverIds.isEmpty()) {
            for (Integer driverId : driverIds) {
                if (driverId <= 0) {
                    throw new IllegalArgumentException("Driver IDs must be defined");
                }
            }
        }

//        if (regions != null && !regions.isEmpty()) {
//            for (String region : regions) {
//                try {
//                    DriverRegion.valueOf(region.toUpperCase());
//                } catch (IllegalArgumentException error) {
//                    throw new IllegalArgumentException("Region does not exist.");
//                }
//            }
//        }

        if (fromDate != null && toDate != null) {
            long daysBeweenFromAndTo = ChronoUnit.DAYS.between(fromDate, toDate);
            // should also check month for Feb and days with 31 days
            // but for brevity im doing 30 here
            if (daysBeweenFromAndTo >= 30) {
                throw new IllegalArgumentException("Too long of a timeframe.");
            }
        }

        DeliveryMetricsResponse deliveryMetricsResponse = deliveryEventService.getMetrics(driverIds, regions, fromDate, toDate);

        return ResponseEntity.status(OK).body(deliveryMetricsResponse);
    }
}
