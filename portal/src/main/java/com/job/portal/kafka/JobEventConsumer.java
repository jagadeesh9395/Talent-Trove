package com.job.portal.kafka;

import com.job.portal.dto.JobDto;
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
        log.info("Received job event for: {}", jobDto.getTitle());
        
        // Find matching subscriptions
        var subscriptions = subscriptionService.findMatchingSubscriptions(
            jobDto.getTags(), 
            List.of(jobDto.getLocation())
        );
        
        if (!subscriptions.isEmpty()) {
            log.info("Found {} matching subscriptions for job: {}", subscriptions.size(), jobDto.getTitle());
            
            // Notify each subscriber
            subscriptions.forEach(subscription -> {
                notificationService.sendJobNotification(
                    subscription.getEmail(),
                    subscription.getName(),
                    jobDto.getTitle(),
                    "/jobs/" + jobDto.getId()
                );
            });
        }
    }
}
