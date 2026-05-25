package com.dmcf.deliverysystem.deliveryEvent.controller;

import com.dmcf.deliverysystem.data.responses.DeliveryMetrics;
import com.dmcf.deliverysystem.deliveryEvent.service.DeliveryEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {
    // Metrics:
        // Number of deliveries by driver 7 within a date interval
        // Number of deliveries by driver 7 with STATUS.FAILED within a date interval
        // Number of deliveries with STATUS.RETURNED within a date interval
        // Number of deliveries in the North
        // Number of deliveries by driver 7 with STATUS.FAILED / number of deliveries total
        // Number of deliveries by driver 7 with STATUS.DELIVERED / number of deliveries total
        // and other permutations...

    private DeliveryEventService deliveryEventService;

    public MetricsController(DeliveryEventService deliveryEventService) {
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
        DeliveryMetrics deliveryMetrics = deliveryEventService.getMetrics(driverIds, regions, fromDate, toDate);

        return ResponseEntity.status(OK).body(deliveryMetrics);
    }
}
