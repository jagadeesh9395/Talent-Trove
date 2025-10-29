package com.job.portal.event;

import com.job.portal.dto.JobDto;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class JobEvent extends ApplicationEvent {
    
    private final JobEventType eventType;
    private final JobDto jobDto;
    
    public JobEvent(Object source, JobEventType eventType, JobDto jobDto) {
        super(source);
        this.eventType = eventType;
        this.jobDto = jobDto;
    }
    
    public enum JobEventType {
        JOB_POSTED,
        JOB_UPDATED,
        JOB_EXPIRED
    }
}
