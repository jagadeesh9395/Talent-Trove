package com.job.portal.kafka;

import com.job.portal.dto.JobDto;
import com.job.portal.dto.SubscriptionDto;
import com.job.portal.service.NotificationService;
import com.job.portal.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobEventConsumer {

    private final SubscriptionService subscriptionService;
    private final NotificationService notificationService;
    
    @KafkaListener(
        topics = "#{'${spring.kafka.topic.job-notification}'}",
        groupId = "#{'${spring.kafka.consumer.group-id}'}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeJobEvent(@Payload JobDto jobDto) {
        log.info("Processing job event for: {} (ID: {})", jobDto.getTitle(), jobDto.getId());
        
        try {
            // Get all active and verified subscriptions
            List<SubscriptionDto> allSubscriptions = subscriptionService.getActiveSubscriptions();
            log.info("Found {} active subscriptions to check against job: {}", allSubscriptions.size(), jobDto.getTitle());
            
            // Find matching subscriptions based on job tags and location
            List<SubscriptionDto> matchingSubscriptions = allSubscriptions.stream()
                .filter(subscription -> {
                    // If subscription has no keywords and no locations, it's a match (subscribed to all jobs)
                    boolean matchesKeywords = subscription.getKeywords() == null || subscription.getKeywords().isEmpty() ||
                            (jobDto.getTags() != null && !jobDto.getTags().isEmpty() &&
                             subscription.getKeywords().stream()
                                 .anyMatch(keyword -> jobDto.getTags().stream()
                                     .anyMatch(tag -> tag.toLowerCase().contains(keyword.toLowerCase()))));
                    
                    boolean matchesLocation = subscription.getLocations() == null || subscription.getLocations().isEmpty() ||
                            (jobDto.getLocation() != null && 
                             subscription.getLocations().stream()
                                 .anyMatch(loc -> jobDto.getLocation().toLowerCase().contains(loc.toLowerCase())));
                    
                    return matchesKeywords || matchesLocation;
                })
                .toList();
            
            log.info("Found {} matching subscriptions for job: {}", matchingSubscriptions.size(), jobDto.getTitle());
            
            if (!matchingSubscriptions.isEmpty()) {
                // Notify each matching subscriber
                matchingSubscriptions.forEach(subscription -> {
                    try {
                        log.debug("Sending notification to: {} for job: {}", subscription.getEmail(), jobDto.getTitle());
                        notificationService.sendJobNotification(
                            subscription.getEmail(),
                            subscription.getName() != null ? subscription.getName() : "Subscriber",
                            jobDto.getTitle(),
                            "/jobs/" + jobDto.getId()
                        );
                        // Update last sent timestamp
                        subscriptionService.updateLastSentTimestamp(subscription.getId());
                    } catch (Exception e) {
                        log.error("Failed to send notification to {}: {}", subscription.getEmail(), e.getMessage(), e);
                    }
                });
            } else {
                log.info("No matching subscriptions found for job: {}", jobDto.getTitle());
            }
        } catch (Exception e) {
            log.error("Error processing job event for job {}: {}", jobDto.getId(), e.getMessage(), e);
        }
    }
}
