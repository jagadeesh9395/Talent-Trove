package com.job.portal.service;

import com.job.portal.dto.JobDto;
import com.job.portal.model.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface JobService {
    
    List<JobDto> getAllJobs();
    
    /**
     * Find active jobs with pagination and sorting
     * @param pageable pagination and sorting information
     * @return page of active jobs
     */
    Page<JobDto> findActiveJobs(Pageable pageable);
    
    Page<JobDto> getAllJobs(Pageable pageable);
    
    JobDto getJobById(String id);
    
    JobDto createJob(JobDto jobDto);
    
    JobDto updateJob(String id, JobDto jobDto);
    
    void deleteJob(String id);
    
    /**
     * Search jobs with advanced filtering and pagination
     */
    Page<JobDto> searchJobs(
            String query,
            String location,
            List<String> jobTypes,
            Double minSalary,
            Double maxSalary,
            Pageable pageable
    );
    
    /**
     * Get distinct locations for location dropdown
     */
    List<String> getDistinctLocations();
    
    /**
     * Convert JobDto to Job entity
     * @param jobDto the job DTO to convert
     * @return the converted Job entity
     */
    Job convertToEntity(JobDto jobDto);
    
    /**
     * Get jobs by company name with pagination
     */
    Page<JobDto> getJobsByCompany(String companyName, Pageable pageable);
    
    /**
     * Get jobs by location with pagination
     */
    Page<JobDto> getJobsByLocation(String location, Pageable pageable);
    
    /**
     * Get jobs by skill with pagination
     */
    Page<JobDto> getJobsBySkill(List<String> skills, Pageable pageable);
    
    /**
     * Get jobs by employment type with pagination
     */
    Page<JobDto> getJobsByEmploymentType(String employmentType, Pageable pageable);
    
    /**
     * Get jobs by experience level with pagination
     */
    Page<JobDto> getJobsByExperienceLevel(String experienceLevel, Pageable pageable);
    
    /**
     * Get remote jobs with pagination
     */
    Page<JobDto> getRemoteJobs(Pageable pageable);
    
    /**
     * Get jobs posted by a specific user with pagination
     */
    Page<JobDto> getJobsPostedByUser(String userId, Pageable pageable);
    
    /**
     * Get total count of active jobs
     */
    long getTotalJobCount();
    
    /**
     * Get featured jobs for the homepage
     */
    List<JobDto> getFeaturedJobs(int count);
    
    /**
     * Get recent jobs
     */
    List<JobDto> getRecentJobs(int count);
    
    /**
     * Get similar jobs based on a job's criteria
     */
    List<JobDto> getSimilarJobs(String jobId, int count);
}
