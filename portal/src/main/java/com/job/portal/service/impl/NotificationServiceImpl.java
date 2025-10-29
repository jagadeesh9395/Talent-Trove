package com.job.portal.service.impl;

import com.job.portal.dto.JobDto;
import com.job.portal.dto.SubscriptionDto;
import com.job.portal.model.Subscription;
import com.job.portal.service.EmailService;
import com.job.portal.service.NotificationService;
import com.job.portal.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailService emailService;
    private final SubscriptionService subscriptionService;
    
    @Override
    public void sendJobNotification(String email, String recipientName, String jobTitle, String jobUrl) {
        log.info("Sending job notification to: {} for job: {}", email, jobTitle);
        emailService.sendJobNotificationEmail(email, recipientName, jobTitle, jobUrl);
    }

    @Override
    public void processJobEvent(JobDto jobDto) {
        log.info("Processing job event for: {}", jobDto.getTitle());
        
        // Find matching subscriptions based on job details
        List<SubscriptionDto> subscriptions = subscriptionService.findMatchingSubscriptions(
            jobDto.getTags(),
            List.of(jobDto.getLocation())
        );
        
        if (!subscriptions.isEmpty()) {
            log.info("Found {} matching subscriptions for job: {}", 
                    subscriptions.size(), jobDto.getTitle());
            notifySubscribers(jobDto, subscriptions);
        }
    }

    @Scheduled(cron = "0 0 9 * * ?") // Run every day at 9 AM
    @Override
    public void sendDailyJobDigests() {
        log.info("Starting to send daily job digests");
        
        // Get all active subscriptions with daily frequency
        List<SubscriptionDto> dailySubscriptions = subscriptionService.getActiveSubscriptions().stream()
                .filter(sub -> "DAILY".equalsIgnoreCase(sub.getFrequency()))
                .collect(Collectors.toList());
        
        processDigests(dailySubscriptions, "daily");
    }

    @Scheduled(cron = "0 0 9 ? * MON") // Run every Monday at 9 AM
    @Override
    public void sendWeeklyJobDigests() {
        log.info("Starting to send weekly job digests");
        
        // Get all active subscriptions with weekly frequency
        List<SubscriptionDto> weeklySubscriptions = subscriptionService.getActiveSubscriptions().stream()
                .filter(sub -> "WEEKLY".equalsIgnoreCase(sub.getFrequency()))
                .collect(Collectors.toList());
        
        processDigests(weeklySubscriptions, "weekly");
    }
    
    private void processDigests(List<SubscriptionDto> subscriptions, String digestType) {
        log.info("Processing {} digests for {} subscribers", digestType, subscriptions.size());
        
        // In a real implementation, we would fetch relevant jobs for each subscriber
        // based on their preferences and send a personalized digest
        
        subscriptions.forEach(subscription -> {
            try {
                // Get relevant jobs for this subscriber (simplified example)
                List<JobDto> jobs = subscriptionService.findMatchingJobsForSubscription(subscription);
                
                if (!jobs.isEmpty()) {
                    if ("daily".equalsIgnoreCase(digestType)) {
                        emailService.sendDailyJobDigest(
                            subscription.getEmail(),
                            subscription.getName(),
                            jobs
                        );
                    } else {
                        emailService.sendWeeklyJobDigest(
                            subscription.getEmail(),
                            subscription.getName(),
                            jobs
                        );
                    }
                    
                    // Update last notified time
                    subscription.setLastNotifiedAt(LocalDateTime.now());
                    subscriptionService.updateSubscription(subscription.getId(), 
                        subscriptionService.convertToDto(subscription.toEntity()));
                }
            } catch (Exception e) {
                log.error("Error sending {} digest to {}: {}", 
                        digestType, subscription.getEmail(), e.getMessage(), e);
            }
        });
    }

    @Override
    public void notifySubscribers(JobDto job, List<SubscriptionDto> subscriptions) {
        log.info("Notifying {} subscribers about job: {}", subscriptions.size(), job.getTitle());
        
        subscriptions.forEach(subscription -> {
            try {
                sendJobNotification(
                    subscription.getEmail(),
                    subscription.getName(),
                    job.getTitle(),
                    "/jobs/" + job.getId()
                );
                
                // Update last notified time
                subscription.setLastNotifiedAt(LocalDateTime.now());
                subscriptionService.updateSubscription(subscription.getId(), 
                    subscriptionService.convertToDto(subscription.toEntity()));
                    
            } catch (Exception e) {
                log.error("Error notifying subscriber {}: {}", 
                        subscription.getEmail(), e.getMessage(), e);
            }
        });
    }

    private SubscriptionDto convertToDto(Subscription subscription) {
        SubscriptionDto dto = new SubscriptionDto();
        dto.setId(subscription.getId());
        dto.setEmail(subscription.getEmail());
        dto.setName(subscription.getName());
        dto.setKeywords(subscription.getKeywords());
        dto.setLocations(subscription.getLocations());
        dto.setFrequency(subscription.getFrequency());
        dto.setIsActive(subscription.getIsActive());
        dto.setLastNotifiedAt(subscription.getLastNotifiedAt());
        return dto;
    }
}
