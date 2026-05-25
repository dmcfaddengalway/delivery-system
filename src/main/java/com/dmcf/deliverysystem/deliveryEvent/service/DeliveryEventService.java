package com.dmcf.deliverysystem.deliveryEvent.service;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.common.constants.Status;
import com.dmcf.deliverysystem.data.requests.CreateDeliveryRequest;
import com.dmcf.deliverysystem.data.queries.DeliveryEventQuery;
import com.dmcf.deliverysystem.deliveryEvent.model.DeliveryEvent;
import com.dmcf.deliverysystem.data.responses.DeliveryMetrics;
import com.dmcf.deliverysystem.deliveryEvent.repository.DeliveryEventRepository;
import com.dmcf.deliverysystem.driver.repository.DriverRepository;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.MessageAttributeValue;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageResponse;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.dmcf.deliverysystem.common.util.CollectionUtils.isNullOrEmpty;
import static java.util.Arrays.stream;

@Service
public class DeliveryEventService {
    private final SqsClient sqsClient;
    private final String queueUrl;
    private final DriverRepository driverRepository;
    private final DeliveryEventRepository deliveryEventRepository;

    private final DeliveryEventQuery.Builder queryBuilder = new DeliveryEventQuery.Builder();

    public DeliveryEventService(DriverRepository driverRepository, DeliveryEventRepository deliveryEventRepository) {
        this.queueUrl = System.getenv("AWS_SQS_QUEUE_URL");
        String region = System.getenv("AWS_REGION");

        // debugging the queue, first queue I made didnt work and couldnt figure out why
        System.out.println("Queue URL: " + queueUrl);

        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new RuntimeException("AWS_SQS_QUEUE_URL environment variable not set. See .env.example for required vars.");
        }

        if (region == null || region.isEmpty()) {
            region = "us-east-1"; // default cuz this is where mine defaulted
        }

        this.sqsClient = SqsClient.builder()
                .region(Region.of(region))
                .build();

        this.driverRepository = driverRepository;
        this.deliveryEventRepository = deliveryEventRepository;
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

    public List<DeliveryEvent> getAnalyticsData(DeliveryEventQuery query) {
        boolean hasDriverIds = isDriverIdSpecified(query);
        boolean hasRegions = isRegionSpecified(query);

        List<DeliveryEvent> data = null;

        if (hasDriverIds && hasRegions) {
            data = this.deliveryEventRepository.findByDriverIdsAndRegions(
                    query.getDriverIds(),
                    query.getRegions()
            );
        } else if (hasDriverIds) {
            data = this.deliveryEventRepository.findByDriverIds(query.getDriverIds());
        } else if (hasRegions) {
            data = this.deliveryEventRepository.findByRegions(query.getRegions());
        } else {
            data = this.deliveryEventRepository.findAll();
        }

        if (query.getFromDate() != null || query.getToDate() != null) {
            data = filterDatesOfDeliveryEvents(data, query);
        }

        return data;
    }

    public DeliveryMetrics getMetrics(List<Integer> driverIds, List<String> regions, LocalDateTime fromDate, LocalDateTime toDate) {
        List<DeliveryEvent> events;
        long totalDeliveries = 0;
        long statusDelivered = 0;
        long statusFailed = 0;
        long deliveredAvgPerDay = 0;

        List<DriverRegion> regionEnumValues = new ArrayList<>();
        if (regions != null && !regions.isEmpty()) {
            for (String region : regions) {
                regionEnumValues.add(DriverRegion.valueOf(region.toUpperCase()));
            }
        }

        // can reuse the same DeliveryEventQuery object and builder pattern
        DeliveryEventQuery metricsQuery = queryBuilder
                .driverIds(driverIds)
                .regions(regionEnumValues)
                .fromDate(fromDate)
                .toDate(toDate)
                .build();

        // we need all filtered events to calculate percentages
        events = getAnalyticsData(metricsQuery);

        totalDeliveries = events.size();
        statusDelivered = events.stream()
                .filter(delivery -> delivery.getStatus() == Status.DELIVERED)
                .count();
        statusFailed = events.stream()
                .filter(delivery -> delivery.getStatus() == Status.FAILED)
                .count();
        // Future: add PICKED_UP, RETURNED and IN_TRANSIT too

        return new DeliveryMetrics(driverIds, regionEnumValues, totalDeliveries, statusDelivered, statusFailed);
    }

    private boolean isRegionSpecified(DeliveryEventQuery query) {
        return !isNullOrEmpty(query.getRegions());
    }

    private boolean isDriverIdSpecified(DeliveryEventQuery query) {
        return !isNullOrEmpty(query.getDriverIds());
    }

    private List<DeliveryEvent> filterDatesOfDeliveryEvents(List<DeliveryEvent> deliveryEvents, DeliveryEventQuery query) {
        List<DeliveryEvent> data = null;
        boolean hasFromDate = query.getFromDate() != null;
        boolean hasToDate = query.getToDate() != null;

        // has both intervals specified
        if (hasFromDate && hasToDate) {
            data = deliveryEvents.stream()
                    .filter(delivEvt -> !delivEvt.getTimestamp().isBefore(query.getFromDate())
                    && !delivEvt.getTimestamp().isAfter(query.getToDate())).toList();
        } else if (hasFromDate) {
            // not specified so give current day
            data = deliveryEvents.stream()
                    .filter(delivEvt -> !delivEvt.getTimestamp().isBefore(query.getFromDate()))
                    .toList();
        } else {
            // TODO: use just the current day from 00.00 to 23.59
            LocalDateTime startOfTheDay = LocalDateTime.now().toLocalDate().atTime(0, 0, 0);
            LocalDateTime endOfTheDay = LocalDateTime.now().toLocalDate().atTime(23, 59, 59);

            data = deliveryEvents.stream()
                    .filter(delivEvt -> !delivEvt.getTimestamp().isBefore(startOfTheDay)
                    && !delivEvt.getTimestamp().isAfter(endOfTheDay)).toList();
        }

        return data;
    }
}
