package com.dmcf.deliverysystem.deliveryEvent.service;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.deliveryEvent.model.DeliveryEvent;
import com.dmcf.deliverysystem.deliveryEvent.repository.DeliveryEventRepository;
import com.dmcf.deliverysystem.driver.repository.DriverRepository;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DeliveryEventService {
    private final SqsClient sqsClient;
    private final String queueUrl;
    private final DriverRepository driverRepository;
    private final DeliveryEventRepository deliveryEventRepository;

    public DeliveryEventService(DriverRepository driverRepository, DeliveryEventRepository deliveryEventRepository) {
        this.queueUrl = System.getenv("AWS_SQS_QUEUE_URL");

        // debugging the queue, first one didnt work and couldnt figure out why
        System.out.println("Queue URL: " + queueUrl);

        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new RuntimeException("AWS_SQS_QUEUE_URL environment variable not set. Please see env.example for required vars.");
        }

        String region = System.getenv("AWS_REGION");
        if (region == null || region.isEmpty()) {
            region = "us-east-1"; // default cuz this is where mine defaulted
        }

        this.sqsClient = SqsClient.builder()
                .region(Region.of(region))
                .build();

        this.driverRepository = driverRepository;
        this.deliveryEventRepository = deliveryEventRepository;
    }

    public List<DeliveryEvent> findAll() {
        return this.deliveryEventRepository.findAll();
    }

    public List<DeliveryEvent> findByDriverId(Integer driverId) {
        return this.deliveryEventRepository.findByDriverId(driverId);
    }

    // Needed plural for when we are in analytics endpoint
    public List<DeliveryEvent> findByDriverIds(List<Integer> driverId) {
        return this.deliveryEventRepository.findByDriverIds(driverId);
    }

    public List<DeliveryEvent> findByDriverIdsAndRegions(List<Integer> driverIds, List<String> regions) {
        List<DriverRegion> regionEnums = new ArrayList<>();

        for (String region : regions) {
            regionEnums.add(DriverRegion.valueOf(region.toUpperCase()));
        }

        return this.deliveryEventRepository.findByDriverIdsAndRegions(driverIds, regionEnums);
    }

    // had to use the full package name or it was confusing it with aws region package
    public List<DeliveryEvent> findByRegions(List<String> regions) {
        List<DriverRegion> regionEnums = new ArrayList<>();

        for (String region : regions) {
            regionEnums.add(DriverRegion.valueOf(region.toUpperCase()));
        }

        return this.deliveryEventRepository.findByRegions(regionEnums);
    }

    public void createDeliveryEventObject(CreateDeliveryRequest request) {
        // First validte the event has required components
        // Assuming we need to have all: driver, packageId and status at minimum (time is auto written)
        if (!driverRepository.existsById(request.getDriverId()) || request.getDriverId() == null) {
            throw new IllegalArgumentException("Driver with an ID of: " + request.getDriverId() + " does not exist.");
        }

        if (request.getStatus() == null) {
            throw new IllegalArgumentException("Status cant be null.");
        }

        if (request.getPackageId() == null) {
            throw new IllegalArgumentException("PackageID cant be null.");
        }

        // Do like we did in driver
        DeliveryEvent newDeliveryEvent = new DeliveryEvent();

        newDeliveryEvent.setPackageId(request.getPackageId());
        newDeliveryEvent.setDriverId(request.getDriverId());
        newDeliveryEvent.setStatus(request.getStatus());

        // Use provided timestamp or default to now
        if (request.getTimestamp() != null) {
            newDeliveryEvent.setTimestamp(request.getTimestamp());
        } else {
            newDeliveryEvent.setTimestamp(java.time.LocalDateTime.now());
        }

        System.out.println("New Delivery Event:" + newDeliveryEvent.toString());

        deliveryEventRepository.save(newDeliveryEvent);

        this.publishEvent(newDeliveryEvent);
    }

    public void publishEvent(DeliveryEvent deliveryEvent) {
        try {
            String messageBody = new ObjectMapper().writeValueAsString(deliveryEvent);

            SendMessageRequest sendMsgRequest = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(messageBody)
                    // i filter by one attribute here on sns, could have done body.
                    // seemed more explicit
                    .messageAttributes(Map.of(
                            "status", MessageAttributeValue.builder()
                                    .stringValue(deliveryEvent.getStatus().toString())
                                    .dataType("String")
                                    .build()
                    ))
                    .build();

            SendMessageResponse response = sqsClient.sendMessage(sendMsgRequest);
            System.out.println("Message sent successfully: " + response.messageId());
        } catch (Exception e) {
            System.err.println("Error sending to SQS: " + e.getMessage());
            throw new RuntimeException("Failed to publish event: " + e.getMessage());
        }
    }
}
