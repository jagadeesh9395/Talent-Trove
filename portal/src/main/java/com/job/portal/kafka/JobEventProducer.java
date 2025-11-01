package com.job.portal.kafka;

import com.job.portal.dto.JobDto;
import com.job.portal.event.JobEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobEventProducer {

    private final KafkaTemplate<String, JobDto> kafkaTemplate;
    private final ApplicationEventPublisher eventPublisher;
    
    @Value("${spring.kafka.topic.job-notification}")
    private String jobNotificationTopic;
    
    public void sendJobPostedEvent(JobDto jobDto) {
        log.info("Sending JOB_POSTED event for job: {}", jobDto.getTitle());
        publishEvent(JobEvent.JobEventType.JOB_POSTED, jobDto);
    }
    
    public void sendJobUpdatedEvent(JobDto jobDto) {
        log.info("Sending JOB_UPDATED event for job: {}", jobDto.getTitle());
        publishEvent(JobEvent.JobEventType.JOB_UPDATED, jobDto);
    }
    
    public void sendJobExpiredEvent(JobDto jobDto) {
        log.info("Sending JOB_EXPIRED event for job: {}", jobDto.getTitle());
        publishEvent(JobEvent.JobEventType.JOB_EXPIRED, jobDto);
    }
    
    private void publishEvent(JobEvent.JobEventType eventType, JobDto jobDto) {
        // Publish application event for synchronous processing
        eventPublisher.publishEvent(new JobEvent(this, eventType, jobDto));
        
        // Send to Kafka for asynchronous processing
        kafkaTemplate.send(jobNotificationTopic, eventType.name(), jobDto);
    }

}
