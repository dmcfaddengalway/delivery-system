package com.dmcf.deliverysystem.deliveryEvent.controller;

import com.dmcf.deliverysystem.deliveryEvent.service.CreateDeliveryRequest;
import com.dmcf.deliverysystem.deliveryEvent.service.DeliveryEventService;
import com.dmcf.deliverysystem.driver.repository.DriverRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/events")
public class DeliveryController {
    private final DeliveryEventService deliveryEventService;

    public DeliveryController(DeliveryEventService deliveryEventService) {
        this.deliveryEventService = deliveryEventService;
    }

    @PostMapping()
    public String createDeliveryEvent(@RequestBody CreateDeliveryRequest request) {
        deliveryEventService.publishEvent(request);

        return "Event published to SQS.";
    }
}
