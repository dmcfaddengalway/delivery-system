package com.dmcf.deliverysystem.deliveryEvent.service;

import com.dmcf.deliverysystem.driver.repository.DriverRepository;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
public class DeliveryEventService {
    private final SqsClient sqsClient;
    private final String queueUrl;
    private final DriverRepository driverRepository;

    public DeliveryEventService(DriverRepository driverRepository) {
        this.queueUrl = System.getenv("AWS_SQS_QUEUE_URL");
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
    }

    public void publishEvent(CreateDeliveryRequest request) {
        // First validte the event has required components
        if (!driverRepository.existsById(request.getDriverId())) {
            throw new IllegalArgumentException("Driver with an ID of: " + request.getDriverId() + " does not exist.");
        }

        if (request.getStatus() == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }

        String messageBody = new ObjectMapper().writeValueAsString(request);

        SendMessageRequest sendMsgRequest = SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageBody(messageBody)
                // Wanted to filter from SQS to an SNS topic based on attribute for specificity
                .messageAttributes(Map.of(
                        "status", MessageAttributeValue.builder()
                                .stringValue(request.getStatus().toString())
                                .dataType("String")
                                .build()
                        ))
                .build();

        sqsClient.sendMessage(sendMsgRequest);
    }
}
