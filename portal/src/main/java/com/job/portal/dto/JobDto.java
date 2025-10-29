package com.job.portal.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.job.portal.model.Job;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDto {

    private String id;

    @NotBlank(message = "Job title is required")
    private String title;

    @NotBlank(message = "Job description is required")
    private String description;

    @NotBlank(message = "Company name is required")
    private String companyName;
    
    private String companyLogo;

    private String location;
    @Builder.Default
    private List<String> skillsRequired = new java.util.ArrayList<>();
    private String employmentType;
    private String experienceLevel;
    private Double salaryMin;
    private Double salaryMax;
    private String salaryCurrency;
    private Boolean isRemote;
    private String jobFunction;
    private String jobUrl;
    private String postedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime postedDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime expiryDate;

    private Boolean isActive;
    private List<String> applications;
    private List<String> tags;

    // For mapping between entity and DTO
    public static JobDto fromEntity(Job job) {
        if (job == null) {
            return null;
        }

        return JobDto.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .companyName(job.getCompanyName())
                .companyLogo(job.getCompanyLogo()) // Add companyLogo mapping
                .location(job.getLocation())
                .skillsRequired(job.getSkillsRequired())
                .employmentType(job.getEmploymentType())
                .experienceLevel(job.getExperienceLevel())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryCurrency(job.getSalaryCurrency())
                .isRemote(job.getIsRemote())
                .jobFunction(job.getJobFunction())
                .jobUrl(job.getJobUrl())
                .postedBy(job.getPostedBy())
                .postedDate(job.getPostedDate())
                .expiryDate(job.getExpiryDate())
                .isActive(job.getIsActive())
                .applications(job.getApplications())
                .tags(job.getTags())
                .build();
    }

    public Job toEntity() {
        return Job.builder()
                .id(this.id)
                .title(this.title)
                .description(this.description)
                .companyName(this.companyName)
                .companyLogo(this.companyLogo) // Add companyLogo mapping
                .location(this.location)
                .skillsRequired(this.skillsRequired)
                .employmentType(this.employmentType)
                .experienceLevel(this.experienceLevel)
                .salaryMin(this.salaryMin)
                .salaryMax(this.salaryMax)
                .salaryCurrency(this.salaryCurrency)
                .isRemote(this.isRemote)
                .jobFunction(this.jobFunction)
                .jobUrl(this.jobUrl)
                .postedBy(this.postedBy)
                .postedDate(this.postedDate)
                .expiryDate(this.expiryDate)
                .isActive(this.isActive)
                .applications(this.applications)
                .tags(this.tags)
                .build();
    }
}
