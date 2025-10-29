package com.job.portal.service;

import com.job.portal.dto.JobDto;
import com.job.portal.dto.SubscriptionDto;
import com.job.portal.model.Subscription;

import java.util.List;

public interface SubscriptionService {
    
    SubscriptionDto createSubscription(SubscriptionDto subscriptionDto);
    
    SubscriptionDto verifySubscription(String token);
    
    SubscriptionDto getSubscriptionById(String id);
    
    SubscriptionDto getSubscriptionByEmail(String email);
    
    List<SubscriptionDto> getAllSubscriptions();
    
    List<SubscriptionDto> getActiveSubscriptions();
    
    SubscriptionDto updateSubscription(String id, SubscriptionDto subscriptionDto);
    
    void deleteSubscription(String id);
    
    void unsubscribe(String email);
    
    List<SubscriptionDto> findMatchingSubscriptions(List<String> keywords, List<String> locations);
    
    void sendVerificationEmail(SubscriptionDto subscriptionDto);

    SubscriptionDto convertToDto(Subscription subscription);
    
    /**
     * Finds jobs that match a given subscription's criteria
     * @param subscriptionDto The subscription containing search criteria
     * @return List of matching JobDto objects
     */
    List<JobDto> findMatchingJobsForSubscription(SubscriptionDto subscriptionDto);
    
    /**
     * Updates the last sent timestamp for a subscription
     * @param subscriptionId The ID of the subscription to update
     */
    void updateLastSentTimestamp(String subscriptionId);
}
