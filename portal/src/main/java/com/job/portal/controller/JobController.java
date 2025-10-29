package com.job.portal.controller;

import com.job.portal.dto.JobDto;
import com.job.portal.kafka.JobEventProducer;
import com.job.portal.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@Tag(name = "Jobs", description = "APIs for managing job postings")
public class JobController {

    private final JobService jobService;
    private final JobEventProducer jobEventProducer;

    @Autowired
    public JobController(JobService jobService, JobEventProducer jobEventProducer) {
        this.jobService = jobService;
        this.jobEventProducer = jobEventProducer;
    }

    @GetMapping
    @Operation(summary = "Get all jobs with pagination")
    public ResponseEntity<Page<JobDto>> getAllJobs(Pageable pageable) {
        return ResponseEntity.ok(jobService.getAllJobs(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a job by ID")
    public ResponseEntity<JobDto> getJobById(@PathVariable String id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new job posting")
    public ResponseEntity<JobDto> createJob(@Valid @RequestBody JobDto jobDto) {
        JobDto createdJob = jobService.createJob(jobDto);
        // Publish job posted event
        jobEventProducer.sendJobPostedEvent(createdJob);
        return new ResponseEntity<>(createdJob, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing job")
    public ResponseEntity<JobDto> updateJob(
            @PathVariable String id,
            @Valid @RequestBody JobDto jobDto) {
        JobDto updatedJob = jobService.updateJob(id, jobDto);
        // Publish job updated event
        jobEventProducer.sendJobUpdatedEvent(updatedJob);
        return ResponseEntity.ok(updatedJob);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a job")
    public ResponseEntity<Void> deleteJob(@PathVariable String id) {
        JobDto job = jobService.getJobById(id);
        jobService.deleteJob(id);
        jobEventProducer.sendJobExpiredEvent(job);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs with filters")
    public ResponseEntity<Page<JobDto>> searchJobs(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) List<String> jobTypes,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @PageableDefault(page = 0, size = 10, sort = "postedDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<JobDto> jobs = jobService.searchJobs(
                query, location, jobTypes, minSalary, maxSalary, pageable
        );
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/company/{companyName}")
    public ResponseEntity<Page<JobDto>> getJobsByCompany(@PathVariable String companyName,
                                                         @PageableDefault(page = 0, size = 10, sort = "postedDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(jobService.getJobsByCompany(companyName, pageable));
    }

    @GetMapping("/location/{location}")
    @Operation(summary = "Get jobs by location")
    public ResponseEntity<Page<JobDto>> getJobsByLocation(
            @PathVariable String location,
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(jobService.getJobsByLocation(location, pageable));
    }

    @GetMapping("/remote")
    @Operation(summary = "Get all remote jobs")
    public ResponseEntity<Page<JobDto>> getRemoteJobs(@PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(jobService.getRemoteJobs(pageable));
    }
}
