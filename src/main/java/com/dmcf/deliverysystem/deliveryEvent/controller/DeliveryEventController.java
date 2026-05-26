package com.dmcf.deliverysystem.deliveryEvent.controller;

import com.dmcf.deliverysystem.data.delivery.CreateDeliveryRequest;
import com.dmcf.deliverysystem.deliveryEvent.entity.DeliveryEvent;
import com.dmcf.deliverysystem.deliveryEvent.service.DeliveryEventService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static javax.security.auth.callback.ConfirmationCallback.OK;

@RestController
@RequestMapping("/api/events")
public class DeliveryEventController {
    private final DeliveryEventService deliveryEventService;

    public DeliveryEventController(DeliveryEventService deliveryEventService) {
        this.deliveryEventService = deliveryEventService;
    }

    @PostMapping()
    public ResponseEntity<DeliveryEvent> createDeliveryEvent(
            @Valid @RequestBody CreateDeliveryRequest request
    ) {
        // im not going to include validating here, but steps:
        // 1. validate we have all info we need (in service)
        // 2. create the event and send to queue for processing
        // 3. then save to DB last
        deliveryEventService.createDeliveryEventObject(request);

        return ResponseEntity.status(OK).build();
    }
}
