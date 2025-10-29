package com.job.portal.service;

import com.job.portal.dto.JobDto;

import java.util.List;

public interface EmailService {
    
    void sendVerificationEmail(String to, String verificationLink);
    
    void sendJobNotificationEmail(String to, String recipientName, String jobTitle, String jobDescription, String jobUrl);
    
    void sendSubscriptionConfirmation(String to, String recipientName);
    
    void sendDailyJobDigest(String to, String recipientName, List<JobDto> jobs);
    
    void sendWeeklyJobDigest(String to, String recipientName, List<JobDto> jobs);
}
