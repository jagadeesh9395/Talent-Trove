package com.job.portal.service;

import com.job.portal.model.Job;
import com.job.portal.model.Subscription;

import java.util.List;

public interface JobAlertService {
    void sendJobAlerts(Job job);
    void sendDailyJobAlerts();
    void sendWeeklyJobAlerts();
    void sendJobAlert(Subscription subscription, Job job);
}
