package com.dmcf.deliverysystem.deliveryEvent.service;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.common.constants.Status;
import com.dmcf.deliverysystem.common.util.CollectionUtils;
import com.dmcf.deliverysystem.data.delivery.CreateDeliveryRequest;
import com.dmcf.deliverysystem.data.delivery.DeliveryEventQuery;
import com.dmcf.deliverysystem.deliveryEvent.entity.DeliveryEvent;
import com.dmcf.deliverysystem.data.delivery.DeliveryMetricsResponse;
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
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static com.dmcf.deliverysystem.common.util.CollectionUtils.isNullOrEmpty;

@Service
public class DeliveryEventService {
    private final SqsClient sqsClient;
    private final String queueUrl;
    private final DeliveryEventRepository deliveryEventRepository;

    private final DeliveryEventQuery.Builder queryBuilder = new DeliveryEventQuery.Builder();

    public DeliveryEventService(DriverRepository driverRepository, DeliveryEventRepository deliveryEventRepository) {
        this.queueUrl = System.getenv("AWS_SQS_QUEUE_URL");
        String region = System.getenv("AWS_REGION");

        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new RuntimeException("AWS_SQS_QUEUE_URL environment variable not set. See .env.example for required vars.");
        }

        if (region == null || region.isEmpty()) {
            region = "us-east-1"; // default cuz this is where mine defaulted
        }

        this.sqsClient = SqsClient.builder()
                .region(Region.of(region))
                .build();

        this.deliveryEventRepository = deliveryEventRepository;
    }

    public void createDeliveryEventObject(CreateDeliveryRequest request) {
        // First validte the event has required components
        // Assuming we need to have all: driver, packageId and status at minimum (time is auto written)
        // Changed validation to use Hibernate

        LocalDateTime timestamp = request.getTimestamp() != null
                ? request.getTimestamp()
                : LocalDateTime.now();

        DeliveryEvent newDeliveryEvent = new DeliveryEvent(
                request.getPackageId(),
                request.getDriverId(),
                request.getStatus(),
                timestamp
        );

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

    public List<DeliveryEvent> getAnalytics(DeliveryEventQuery query) {
        boolean hasDriverIds = isDriverIdSpecified(query);
        boolean hasRegions = isRegionSpecified(query);

        List<DeliveryEvent> deliveryEventList;

        if (hasDriverIds && hasRegions) {
            deliveryEventList = this.deliveryEventRepository.findByDriverIdsAndRegions(
                    query.getDriverIds(),
                    query.getRegions()
            );
        } else if (hasDriverIds) {
            deliveryEventList = this.deliveryEventRepository.findByDriverIds(query.getDriverIds());
        } else if (hasRegions) {
            deliveryEventList = this.deliveryEventRepository.findByRegions(query.getRegions());
        } else {
            deliveryEventList = this.deliveryEventRepository.findAll();
        }

        // now filter data for between dates
        if (query.getFromDate() != null || query.getToDate() != null) {
            deliveryEventList = filterDatesOfDeliveryEvents(deliveryEventList, query);
        }

        return deliveryEventList;
    }

    public DeliveryMetricsResponse getMetrics(List<Integer> driverIds, List<String> regions, String metricToTrack, LocalDateTime fromDate, LocalDateTime toDate) {
        if (fromDate != null && toDate != null) {
            long daysBeweenFromAndTo = ChronoUnit.DAYS.between(fromDate, toDate);
            // should also check month for Feb and days with 31 days
            // but for brevity im doing 30 here
            if (daysBeweenFromAndTo >= 30) {
                throw new IllegalArgumentException("Too long of a timeframe.");
            }
        }

        List<DeliveryEvent> events;
        long totalDeliveries = 0;
        long statusDelivered = 0;
        long statusFailed = 0;
        long deliveredAvgPerDay = 0;

        List<DriverRegion> regionEnumValues = CollectionUtils.convertStringToDriverRegions(regions);

        // can reuse the same DeliveryEventQuery object and builder pattern
        DeliveryEventQuery metricsQuery = queryBuilder
                .driverIds(driverIds)
                .regions(regionEnumValues)
                .metricToTrack(metricToTrack)
                .fromDate(fromDate)
                .toDate(toDate)
                .build();

        // we need all filtered events to calculate percentages
        events = getAnalytics(metricsQuery);

        double metricValue = calculateMetrics(metricToTrack, events, fromDate, toDate);

        return new DeliveryMetricsResponse(metricValue, metricToTrack, driverIds, regionEnumValues, fromDate, toDate);
    }

    private double calculateMetrics(
            String metricToTrack,
            List<DeliveryEvent> events,
            LocalDateTime fromDate,
            LocalDateTime toDate
    ) {
        long totalSuccessfulDeliveries = events.stream()
                .filter(delivery -> delivery.getStatus() == Status.DELIVERED)
                .count();

        long days;
        if (metricToTrack.equalsIgnoreCase("delivery_rate")) {
            return events.isEmpty() ? 0 : (double) totalSuccessfulDeliveries / events.size();
        } else if (metricToTrack.equalsIgnoreCase("delivered_avg_per_day")) {
            if (fromDate != null && toDate != null) {
                days = ChronoUnit.DAYS.between(fromDate, toDate);

                return days == 0 ? totalSuccessfulDeliveries : (double) totalSuccessfulDeliveries / days;
            } else {
                // also could have just calc'd from first event date to last date
                throw new IllegalArgumentException("From and To Dates must be provided.");
            }
        } else if (metricToTrack.equalsIgnoreCase("total_deliveries")) {
            return events.size();
        } else {
            throw new IllegalArgumentException("Not a valid metric to query for");
        }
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
                    .filter(delivEvt ->
                        !delivEvt.getTimestamp().isBefore(query.getFromDate())
                        && !delivEvt.getTimestamp().isAfter(query.getToDate())
                    )
                    .toList();
        } else if (hasFromDate) {
            // toDate not specified so give from today on
            data = deliveryEvents.stream()
                    .filter(delivEvt -> !delivEvt.getTimestamp().isBefore(query.getFromDate()))
                    .toList();
        } else {
            // TODO: use just the current day from 00.00 to 23.59
            LocalDateTime startOfTheDay = LocalDateTime.now().toLocalDate().atTime(0, 0, 0);
            LocalDateTime endOfTheDay = LocalDateTime.now().toLocalDate().atTime(23, 59, 59);

            data = deliveryEvents.stream()
                    .filter(delivEvt ->
                        !delivEvt.getTimestamp().isBefore(startOfTheDay)
                        && !delivEvt.getTimestamp().isAfter(endOfTheDay)
                    )
                    .toList();
        }

        return data;
    }
}
