package com.job.portal.service;

import com.job.portal.dto.JobDto;
import com.job.portal.dto.SubscriptionDto;

import java.util.List;

public interface NotificationService {
    
    void sendJobNotification(String email, String recipientName, String jobTitle, String jobUrl);
    
    void processJobEvent(JobDto jobDto);
    
    void sendDailyJobDigests();
    
    void sendWeeklyJobDigests();
    
    void notifySubscribers(JobDto job, List<SubscriptionDto> subscriptions);
}
