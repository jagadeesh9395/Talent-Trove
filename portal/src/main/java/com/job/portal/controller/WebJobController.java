package com.job.portal.controller;

import com.job.portal.dto.JobDto;
import com.job.portal.model.JobType;
import com.job.portal.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/jobs")
@Slf4j
public class WebJobController {

    private static final int FEATURED_JOBS_COUNT = 6;
    
    @Autowired
    public WebJobController(JobService jobService) {
        this.jobService = jobService;
    }
    
    @GetMapping("/")
    public String home(Model model) {
        // Get featured jobs (most recent active jobs)
        Pageable featuredJobsPageable = PageRequest.of(0, FEATURED_JOBS_COUNT, Sort.by("postedDate").descending());
        Page<JobDto> featuredJobs = jobService.findActiveJobs(featuredJobsPageable);
        
        // Get distinct locations for the search form
        List<String> locations = jobService.getDistinctLocations();
        
        if (!model.containsAttribute("jobDto")) {
            model.addAttribute("jobDto", new JobDto());
        }
        
        model.addAttribute("featuredJobs", featuredJobs.getContent());
        model.addAttribute("locations", locations);
        model.addAttribute("jobTypes", JobType.values());
        
        return "index";
    }
    
    @PostMapping("")
    public String createJobFromIndex(@Valid @ModelAttribute("jobDto") JobDto jobDto,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {
        
        // Set default values
        if (jobDto.getPostedDate() == null) {
            jobDto.setPostedDate(LocalDate.now().atStartOfDay());
        }
        jobDto.setIsActive(true);
        jobDto.setPostedBy("anonymous");
        
        // Validate employmentType
        if (jobDto.getEmploymentType() != null && !jobDto.getEmploymentType().trim().isEmpty()) {
            try {
                // Convert to uppercase and replace hyphens with underscores to match enum format
                String enumValue = jobDto.getEmploymentType().toUpperCase().replace('-', '_');
                JobType jobType = JobType.valueOf(enumValue);
                // Update the employmentType with the properly formatted value
                jobDto.setEmploymentType(jobType.name());
            } catch (IllegalArgumentException e) {
                result.rejectValue("employmentType", "invalid.employmentType", 
                    "Invalid employment type. Must be one of: " + 
                    Arrays.stream(JobType.values())
                          .map(JobType::name)
                          .collect(Collectors.joining(", ")));
            }
        } else {
            result.rejectValue("employmentType", "required.employmentType", "Employment type is required");
        }
        
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.jobDto", result);
            redirectAttributes.addFlashAttribute("jobDto", jobDto);
            return "redirect:/#post";
        }
        
        try {
            JobDto createdJob = jobService.createJob(jobDto);
            redirectAttributes.addFlashAttribute("successMessage", "Job posted successfully!");
            return "redirect:/jobs/" + createdJob.getId();
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Error posting job: " + e.getMessage());
            redirectAttributes.addFlashAttribute("jobDto", jobDto);
            return "redirect:/#post";
        }
    }

    private final JobService jobService;
    private static final int DEFAULT_PAGE_SIZE = 10;

    @GetMapping
    public String listJobs(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) Double minSalary,
            @RequestParam(required = false) Double maxSalary,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, DEFAULT_PAGE_SIZE, Sort.by("postedDate").descending());
        
        // Convert jobType string to list if not null, empty, or "All"
        List<String> jobTypes = null;
        if (StringUtils.hasText(jobType) && !jobType.equalsIgnoreCase("all")) {
            jobTypes = List.of(jobType);
        }
        
        // Get jobs based on search criteria
        Page<JobDto> jobPage = jobService.searchJobs(
                query,
                location,
                jobTypes,
                minSalary,
                maxSalary,
                pageable
        );
        
        log.debug("Search parameters - query: {}, location: {}, jobType: {}, minSalary: {}, maxSalary: {}",
                query, location, jobType, minSalary, maxSalary);
        log.debug("Found {} jobs", jobPage.getTotalElements());
        
        // Add search results and pagination info to model
        model.addAttribute("jobs", jobPage.getContent());
        model.addAttribute("page", page);
        model.addAttribute("totalPages", jobPage.getTotalPages());
        model.addAttribute("totalItems", jobPage.getTotalElements());
        
        // Add search parameters to model for form repopulation
        model.addAttribute("param", new HashMap<String, String>() {{
            put("query", query);
            put("location", location);
            put("jobType", jobType != null ? jobType : "");
        }});
        
        // For dropdowns
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("locations", jobService.getDistinctLocations());
        
        return "jobs/list";
    }

    @GetMapping("/{id}")
    public String viewJob(@PathVariable String id, Model model) {
        JobDto job = jobService.getJobById(id);
        model.addAttribute("job", job);
        return "jobs/view";
    }

    @GetMapping("/new")
    public String showCreateJobForm(Model model) {
        if (!model.containsAttribute("job")) {
            JobDto jobDto = new JobDto();
            jobDto.setIsActive(true); // Default to active
            model.addAttribute("job", jobDto);
        }
        // Add job types to the model for the form dropdown
        model.addAttribute("jobTypes", JobType.values());
        return "jobs/post";
    }
    
    @PostMapping("/post")
    public String createJob(@Valid @ModelAttribute("job") JobDto jobDto,
                          BindingResult result,
                          RedirectAttributes redirectAttributes) {
        
        // Validate employmentType
        if (jobDto.getEmploymentType() != null && !jobDto.getEmploymentType().trim().isEmpty()) {
            try {
                // Convert to uppercase and replace hyphens with underscores to match enum format
                String enumValue = jobDto.getEmploymentType().toUpperCase().replace('-', '_');
                JobType jobType = JobType.valueOf(enumValue);
                // Update the employmentType with the properly formatted value
                jobDto.setEmploymentType(jobType.name());
            } catch (IllegalArgumentException e) {
                result.rejectValue("employmentType", "invalid.employmentType", 
                    "Invalid employment type. Must be one of: " + 
                    Arrays.stream(JobType.values())
                          .map(JobType::name)
                          .collect(Collectors.joining(", ")));
            }
        } else {
            result.rejectValue("employmentType", "required.employmentType", "Employment type is required");
        }
        
        // Set default values if not provided
        if (jobDto.getPostedDate() == null) {
            jobDto.setPostedDate(LocalDate.now().atStartOfDay());
        }
        jobDto.setPostedBy("admin@example.com");
        
        if (result.hasErrors()) {
            // Add the job types to the model for the form dropdown
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.job", result);
            redirectAttributes.addFlashAttribute("job", jobDto);
            return "redirect:/jobs/new";
        }
        
        try {
            JobDto createdJob = jobService.createJob(jobDto);
            redirectAttributes.addFlashAttribute("successMessage", "Job posted successfully!");
            return "redirect:/jobs/" + createdJob.getId();
        } catch (Exception e) {
            // Log the error
            e.printStackTrace();
            
            // Add error message and maintain form data
            redirectAttributes.addFlashAttribute("errorMessage", "Error posting job: " + e.getMessage());
            redirectAttributes.addFlashAttribute("job", jobDto);
            
            // Return to the form with the entered data
            return "redirect:/jobs/new";
        }
    }

    @GetMapping("/search")
    public String searchJobs(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        return listJobs(query, null, null, null, null, page, model);
    }
}
