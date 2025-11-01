package com.job.portal.service.impl;

import com.job.portal.dto.JobDto;
import com.job.portal.exception.ResourceNotFoundException;
import com.job.portal.kafka.JobEventProducer;
import com.job.portal.model.Job;
import com.job.portal.repository.JobRepository;
import com.job.portal.repository.projection.LocationProjection;
import com.job.portal.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final ModelMapper modelMapper;
    private final MongoTemplate mongoTemplate;
    private final JobEventProducer jobEventProducer;
    private final KafkaTemplate<String, JobDto> kafkaTemplate;

    @Override
    public List<JobDto> getAllJobs() {
        log.info("Fetching all active jobs");
        return jobRepository.findByIsActiveTrueOrderByPostedDateDesc().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<JobDto> findActiveJobs(Pageable pageable) {
        log.info("Finding active jobs with pagination");
        var page = jobRepository.findByIsActiveTrueOrderByPostedDateDesc(pageable);
        return page.map(this::convertToDto);
    }

    @Override
    public Page<JobDto> getAllJobs(Pageable pageable) {
        log.info("Fetching all jobs with pagination");
        var page = jobRepository.findByIsActiveTrueOrderByPostedDateDesc(pageable);
        List<JobDto> jobDtos = page.getContent().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return new PageImpl<>(jobDtos, pageable, page.getTotalElements());
    }

    @Override
    public JobDto getJobById(String id) {
        log.info("Fetching job with id: {}", id);
        Job job = jobRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        return convertToDto(job);
    }

    @Override
    public JobDto createJob(JobDto jobDto) {
        log.info("Creating new job with title: {}", jobDto.getTitle());
        Job job = convertToEntity(jobDto);
        job.setPostedDate(LocalDateTime.now());
        job.setIsActive(true);
        job.setViewCount(0);
        Job savedJob = jobRepository.save(job);
        jobEventProducer.sendJobPostedEvent(convertToDto(savedJob));
        log.info("Created job with id: {}", savedJob.getId());
        return convertToDto(savedJob);
    }

    @Override
    public JobDto updateJob(String id, JobDto jobDto) {
        log.info("Updating job with id: {}", id);
        Job existingJob = jobRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));

        // Update fields from DTO to existing entity
        modelMapper.map(jobDto, existingJob);
        existingJob.setId(id);
        existingJob.setUpdatedAt(LocalDateTime.now());

        Job updatedJob = jobRepository.save(existingJob);
        log.info("Updated job with id: {}", id);
        return convertToDto(updatedJob);
    }

    @Override
    public void deleteJob(String id) {
        log.info("Deleting job with id: {}", id);
        Job job = jobRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        job.setIsActive(false);
        jobRepository.save(job);
        log.info("Soft deleted job with id: {}", id);
    }

    @Override
    public Page<JobDto> searchJobs(String query, String location, List<String> jobTypes,
                                   Double minSalary, Double maxSalary, Pageable pageable) {
        log.info("Searching jobs with query: {}, location: {}, jobTypes: {}, minSalary: {}, maxSalary: {}",
                query, location, jobTypes, minSalary, maxSalary);

        Query searchQuery = new Query();
        List<Criteria> criteria = new ArrayList<>();

        // Text search
        if (StringUtils.hasText(query)) {
            criteria.add(new Criteria().orOperator(
                    Criteria.where("title").regex(Pattern.quote(query), "i"),
                    Criteria.where("description").regex(Pattern.quote(query), "i"),
                    Criteria.where("companyName").regex(Pattern.quote(query), "i"),
                    Criteria.where("skillsRequired").regex(Pattern.quote(query), "i")
            ));
        }

        // Location filter
        if (StringUtils.hasText(location)) {
            criteria.add(Criteria.where("location").regex(Pattern.quote(location), "i"));
        }

        // Job type filter
        if (jobTypes != null && !jobTypes.isEmpty()) {
            criteria.add(Criteria.where("employmentType").in(jobTypes));
        }

        // Salary range filter
        if (minSalary != null || maxSalary != null) {
            Criteria salaryCriteria = new Criteria();
            if (minSalary != null) {
                salaryCriteria.and("maxSalary").gte(minSalary);
            }
            if (maxSalary != null) {
                salaryCriteria.and("minSalary").lte(maxSalary);
            }
            criteria.add(salaryCriteria);
        }

        // Add active jobs criteria
        searchQuery.addCriteria(Criteria.where("isActive").is(true));

        // Add other criteria if they exist
        if (!criteria.isEmpty()) {
            searchQuery.addCriteria(new Criteria().andOperator(criteria.toArray(new Criteria[0])));
        }

        // Count total results
        long total = mongoTemplate.count(searchQuery, Job.class);

        // Apply pagination
        searchQuery.with(pageable);

        // Execute query
        List<Job> jobs = mongoTemplate.find(searchQuery, Job.class);

        // Convert to DTOs
        List<JobDto> jobDtos = jobs.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return new PageImpl<>(jobDtos, pageable, total);
    }


    @Override
    public List<String> getDistinctLocations() {
        log.info("Fetching distinct job locations");
        return jobRepository.findAllDistinctLocations().stream()
                .map(LocationProjection::getLocation)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public Page<JobDto> getJobsByCompany(String companyName, Pageable pageable) {
        return null;
    }


    @Override
    public Page<JobDto> getJobsByLocation(String location, Pageable pageable) {
        log.info("Fetching jobs by location: {}", location);
        return jobRepository.findByLocationIgnoreCaseAndIsActiveTrue(location, pageable)
                .map(this::convertToDto);
    }

    @Override
    public Page<JobDto> getJobsBySkill(List<String> skills, Pageable pageable) {
        log.info("Fetching jobs by skills: {}", skills);
        return jobRepository.findBySkillsRequiredInAndIsActiveTrue(skills, pageable)
                .map(this::convertToDto);
    }

    @Override
    public Page<JobDto> getJobsByEmploymentType(String employmentType, Pageable pageable) {
        log.info("Fetching jobs by employment type: {}", employmentType);
        return jobRepository.findByEmploymentTypeAndIsActiveTrue(employmentType, pageable)
                .map(this::convertToDto);
    }

    @Override
    public Page<JobDto> getJobsByExperienceLevel(String experienceLevel, Pageable pageable) {
        log.info("Fetching jobs by experience level: {}", experienceLevel);
        return jobRepository.findByExperienceLevelAndIsActiveTrue(experienceLevel, pageable)
                .map(this::convertToDto);
    }

    @Override
    public Page<JobDto> getRemoteJobs(Pageable pageable) {
        log.info("Fetching remote jobs");
        return jobRepository.findByIsRemoteTrueAndIsActiveTrue(pageable)
                .map(this::convertToDto);
    }

    @Override
    public Page<JobDto> getJobsPostedByUser(String userId, Pageable pageable) {
        log.info("Fetching jobs posted by user: {}", userId);
        return jobRepository.findByPostedByAndIsActiveTrue(userId, pageable)
                .map(this::convertToDto);
    }

    @Override
    public long getTotalJobCount() {
        log.info("Fetching total job count");
        return jobRepository.countByIsActiveTrue();
    }

    @Override
    public List<JobDto> getFeaturedJobs(int count) {
        return List.of();
    }

    @Override
    public List<JobDto> getRecentJobs(int count) {
        return List.of();
    }

    @Override
    public List<JobDto> getSimilarJobs(String jobId, int count) {
        return List.of();
    }

    private JobDto convertToDto(Job job) {
        return modelMapper.map(job, JobDto.class);
    }

    public Job convertToEntity(JobDto jobDto) {
        return modelMapper.map(jobDto, Job.class);
    }
}
