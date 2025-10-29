package com.job.portal.service.scheduler;

import com.job.portal.dto.JobDto;
import com.job.portal.dto.SubscriptionDto;
import com.job.portal.service.EmailService;
import com.job.portal.service.JobService;
import com.job.portal.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Scheduled job for sending weekly job alert digests to subscribers.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JobAlertScheduler {

    private final SubscriptionService subscriptionService;
    private final JobService jobService;
    private final EmailService emailService;
    private final SpringTemplateEngine templateEngine;
    
    // Run every Monday at 9:00 AM
    @Scheduled(cron = "0 0 9 * * MON")
    public void sendWeeklyJobDigests() {
        log.info("Starting weekly job digest scheduler");
        
        // Get date range for the past week
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusWeeks(1);
        
        // Format dates for display
        String weekRange = String.format("%s to %s", 
            startDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
            endDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy")));
        
        // Get all active subscriptions
        List<SubscriptionDto> activeSubscriptions = subscriptionService.getActiveSubscriptions();
        log.info("Found {} active subscriptions for weekly digest", activeSubscriptions.size());
        
        // Process each subscription
        for (SubscriptionDto subscription : activeSubscriptions) {
            try {
                // Get jobs matching subscription criteria from the past week
                List<JobDto> matchingJobs = findMatchingJobs(subscription, startDate);
                
                if (!matchingJobs.isEmpty()) {
                    log.info("Sending weekly digest with {} jobs to {}", 
                            matchingJobs.size(), 
                            subscription.getEmail());
                    
                    // Send weekly digest email asynchronously
                    emailService.sendWeeklyJobDigest(
                        subscription.getEmail(),
                        subscription.getName() != null ? subscription.getName() : "Job Seeker",
                        matchingJobs
                    );
                    
                    // Update last sent timestamp
                    subscriptionService.updateLastSentTimestamp(subscription.getId());
                } else {
                    log.debug("No matching jobs found for subscription: {}", subscription.getEmail());
                }
            } catch (Exception e) {
                log.error("Error processing subscription for {}: {}", 
                        subscription.getEmail(), e.getMessage(), e);
            }
        }
        
        log.info("Completed weekly job digest scheduler");
    }
    
    /**
     * Find jobs matching the subscription criteria posted after the given date.
     */
    private List<JobDto> findMatchingJobs(SubscriptionDto subscription, LocalDate sinceDate) {
        // Build search criteria based on subscription
        String keywords = subscription.getKeywords() != null ? String.join(" ", subscription.getKeywords()) : "";
        String location = subscription.getLocations() != null && !subscription.getLocations().isEmpty() ? 
                         subscription.getLocations().get(0) : null;
        List<String> jobTypes = subscription.getJobTypes();
        Double minSalary = subscription.getMinSalary();
        Double maxSalary = subscription.getMaxSalary();
        
        // Get jobs matching the criteria
        // Note: This is a simplified example - you might need to adjust based on your JobService implementation
        return jobService.searchJobs(
            keywords,
            location,
            jobTypes,
            minSalary,
            maxSalary,
            null // No pagination for now, consider adding pagination for large result sets
        ).getContent().stream()
            .filter(job -> job.getPostedDate() != null && 
                          job.getPostedDate().toLocalDate().isAfter(sinceDate))
            .collect(Collectors.toList());
    }
}
