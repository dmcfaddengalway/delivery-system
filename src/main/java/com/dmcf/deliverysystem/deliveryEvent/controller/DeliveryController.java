package com.dmcf.deliverysystem.deliveryEvent.controller;

import com.dmcf.deliverysystem.deliveryEvent.service.CreateDeliveryRequest;
import com.dmcf.deliverysystem.deliveryEvent.service.DeliveryEventService;
import com.dmcf.deliverysystem.driver.repository.DriverRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/events")
public class DeliveryController {
    private final DeliveryEventService deliveryEventService;

    public DeliveryController(DeliveryEventService deliveryEventService) {
        this.deliveryEventService = deliveryEventService;
    }

    @PostMapping()
    public String createDeliveryEvent(@RequestBody CreateDeliveryRequest request) {
        // im not going to include validating here, but steps:
        // 1. validate we have all info we need (in service)
        // 2. create the event and send to queue for processing
        // 3. then save to DB last
        deliveryEventService.createDeliveryEventObject(request);

        return "DeliveryEvent published to SQS Queue.";
    }

//    @PostMapping("/batch")
//    public String createDeliveryEventsBatch(@RequestBody java.util.List<CreateDeliveryRequest> requests) {
//        for (CreateDeliveryRequest request : requests) {
//            deliveryEventService.publishEvent(request);
//        }
//
//        return "Batch of " + requests.size() + " delivery events published to SQS Queue.";
//    }
}
