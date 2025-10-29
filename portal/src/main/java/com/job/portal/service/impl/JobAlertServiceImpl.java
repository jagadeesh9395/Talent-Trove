package com.job.portal.service.impl;

import com.job.portal.model.Job;
import com.job.portal.model.Subscription;
import java.util.Collections;
import com.job.portal.repository.JobRepository;
import com.job.portal.repository.SubscriptionRepository;
import com.job.portal.service.EmailService;
import com.job.portal.service.JobAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobAlertServiceImpl implements JobAlertService {

    private final SubscriptionRepository subscriptionRepository;
    private final JobRepository jobRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public void sendJobAlerts(Job job) {
        log.info("Sending job alerts for job: {}", job.getTitle());
        
        // Find all active and verified subscriptions that match the job criteria
        List<Subscription> matchingSubscriptions = subscriptionRepository.findMatchingSubscriptions(
            job.getTags(), 
            Collections.singletonList(job.getLocation()),
            Collections.singletonList(job.getEmploymentType())
        );
        
        log.info("Found {} matching subscriptions for job: {}", matchingSubscriptions.size(), job.getTitle());
        
        // Send alerts to each matching subscription
        matchingSubscriptions.forEach(subscription -> sendJobAlert(subscription, job));
    }

    @Override
    @Scheduled(cron = "0 0 9 * * ?") // Run every day at 9 AM
    @Transactional
    public void sendDailyJobAlerts() {
        log.info("Starting daily job alerts");
        
        // Get all subscriptions with DAILY frequency
        List<Subscription> subscriptions = subscriptionRepository
            .findByFrequencyAndIsActiveTrueAndIsVerifiedTrue("DAILY");
            
        processJobAlerts(subscriptions);
    }

    @Override
    @Scheduled(cron = "0 0 9 ? * MON") // Run every Monday at 9 AM
    @Transactional
    public void sendWeeklyJobAlerts() {
        log.info("Starting weekly job alerts");
        
        // Get all subscriptions with WEEKLY frequency
        List<Subscription> subscriptions = subscriptionRepository
            .findByFrequencyAndIsActiveTrueAndIsVerifiedTrue("WEEKLY");
            
        processJobAlerts(subscriptions);
    }

    @Override
    @Transactional
    public void sendJobAlert(Subscription subscription, Job job) {
        try {
            log.info("Sending job alert for subscription: {} - Job: {}", 
                    subscription.getEmail(), job.getTitle());
            
            // Send email notification
            emailService.sendJobNotificationEmail(
                subscription.getEmail(),
                subscription.getName(),
                job.getTitle(),
                job.getDescription(),
                "/jobs/" + job.getId()
            );
            
            // Update last notified time
            subscription.setLastNotifiedAt(LocalDateTime.now());
            subscriptionRepository.save(subscription);
            
            log.info("Job alert sent successfully to: {}", subscription.getEmail());
            
        } catch (Exception e) {
            log.error("Failed to send job alert to: {}", subscription.getEmail(), e);
        }
    }

    private void processJobAlerts(List<Subscription> subscriptions) {
        if (subscriptions.isEmpty()) {
            log.info("No active subscriptions found for this alert type");
            return;
        }
        
        log.info("Processing {} subscriptions", subscriptions.size());
        
        subscriptions.forEach(subscription -> {
            try {
                // Find new jobs since last notification
                List<Job> newJobs = jobRepository.findNewJobsForSubscription(
                    subscription.getKeywords(),
                    subscription.getLocations(),
                    subscription.getJobTypes(),
                    subscription.getLastNotifiedAt()
                );
                
                if (!newJobs.isEmpty()) {
                    log.info("Found {} new jobs for subscription: {}", 
                            newJobs.size(), subscription.getEmail());
                    
                    // For daily/weekly digests, we might want to send a summary email
                    // For now, we'll send individual alerts for each job
                    newJobs.forEach(job -> sendJobAlert(subscription, job));
                    
                    // Update last notified time
                    subscription.setLastNotifiedAt(LocalDateTime.now());
                    subscriptionRepository.save(subscription);
                }
                
            } catch (Exception e) {
                log.error("Error processing subscription: {}", subscription.getEmail(), e);
            }
        });
    }
}
