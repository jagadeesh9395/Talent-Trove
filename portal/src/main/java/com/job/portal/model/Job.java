package com.job.portal.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "jobs")
public class Job {
    
    @Id
    private String id;
    private String title;
    private String description;
    private String companyName;
    private String companyLogo;
    private String location;
    @Builder.Default
    private List<String> skillsRequired = new java.util.ArrayList<>();
    private String employmentType; // FULL_TIME, PART_TIME, CONTRACT, etc.
    private String experienceLevel; // ENTRY, MID, SENIOR, etc.
    private Double salaryMin;
    private Double salaryMax;
    private String salaryCurrency;
    private Boolean isRemote;
    private String jobFunction;
    private String jobUrl;
    private String postedBy; // User ID of the poster
    private LocalDateTime postedDate;
    private LocalDateTime expiryDate;
    private Boolean isActive;
    private List<String> applications; // List of application IDs
    private Integer viewCount;
    private List<String> tags;
    
    // Audit fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
}
