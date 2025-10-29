package com.job.portal.dto;

import com.job.portal.model.Subscription;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionDto {
    
    private String id;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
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
    private Boolean isVerified;
    private String verificationToken;
    private LocalDateTime lastNotifiedAt;
    private LocalDateTime createdAt;
    
    // For mapping between entity and DTO
    public static SubscriptionDto fromEntity(Subscription subscription) {
        if (subscription == null) {
            return null;
        }
        return SubscriptionDto.builder()
                .id(subscription.getId())
                .email(subscription.getEmail())
                .name(subscription.getName())
                .keywords(subscription.getKeywords())
                .locations(subscription.getLocations())
                .jobTypes(subscription.getJobTypes())
                .minSalary(subscription.getMinSalary())
                .maxSalary(subscription.getMaxSalary())
                .frequency(subscription.getFrequency() != null ? subscription.getFrequency() : "DAILY")
                .experienceLevel(subscription.getExperienceLevel())
                .isActive(subscription.getIsActive())
                .isVerified(subscription.getIsVerified())
                .verificationToken(subscription.getVerificationToken())
                .createdAt(subscription.getCreatedAt())
                .build();
    }
    
    public Subscription toEntity() {
        return Subscription.builder()
                .id(this.id)
                .email(this.email)
                .name(this.name)
                .keywords(this.keywords)
                .locations(this.locations)
                .jobTypes(this.jobTypes)
                .minSalary(this.minSalary)
                .maxSalary(this.maxSalary)
                .frequency(this.frequency)
                .experienceLevel(this.experienceLevel)
                .isActive(this.isActive != null ? this.isActive : true)
                .isVerified(this.isVerified != null ? this.isVerified : false)
                .verificationToken(this.verificationToken)
                .build();
    }
}
