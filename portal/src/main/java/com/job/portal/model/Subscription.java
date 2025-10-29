package com.job.portal.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "subscriptions")
public class Subscription {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String email;
    
    private String name;
    private List<String> keywords;
    private List<String> locations;
    private List<String> jobTypes;
    private Double minSalary;
    private Double maxSalary;
    private String frequency; // DAILY, WEEKLY, INSTANT
    private String experienceLevel; // Storing the selected experience level
    private Boolean isActive;
    private String verificationToken;
    private Boolean isVerified;
    
    // Audit fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastNotifiedAt;
}
