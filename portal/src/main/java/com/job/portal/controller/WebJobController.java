package com.job.portal.controller;

import com.job.portal.dto.JobDto;
import com.job.portal.model.JobType;
import com.job.portal.service.EmailService;
import com.job.portal.service.JobService;
import jakarta.validation.Valid;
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

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;


@Controller
@RequestMapping("/jobs")
@Slf4j
public class WebJobController {

    private static final int FEATURED_JOBS_COUNT = 6;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private final JobService jobService;
    private final EmailService emailService;

    @Autowired
    public WebJobController(JobService jobService, EmailService emailService) {
        this.jobService = jobService;
        this.emailService = emailService;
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
            // Redirect to confirmation page with job ID
            return "redirect:/jobs/confirmation?jobId=" + createdJob.getId();
        } catch (Exception e) {
            log.error("Error creating job: ", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error posting job: " + e.getMessage());
            redirectAttributes.addFlashAttribute("jobDto", jobDto);
            return "redirect:/#post";
        }
    }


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
        try {
            JobDto job = jobService.getJobById(id);
            if (job == null) {
                log.warn("Job not found with ID: {}", id);
                return "redirect:/jobs?error=not_found";
            }
            model.addAttribute("job", job);
            model.addAttribute("formattedDate", formatDate(job.getPostedDate()));
            return "jobs/view";
        } catch (Exception e) {
            log.error("Error fetching job with ID: " + id, e);
            return "redirect:/jobs?error=server_error";
        }
    }

    @GetMapping("/{id}/edit")
    public String editJobForm(@PathVariable String id, Model model) {
        try {
            JobDto job = jobService.getJobById(id);
            if (job == null) {
                log.warn("Job not found for editing - ID: {}", id);
                return "redirect:/jobs?error=not_found";
            }
            model.addAttribute("job", job);
            model.addAttribute("jobTypes", JobType.values());
            return "jobs/post";
        } catch (Exception e) {
            log.error("Error loading job for editing - ID: " + id, e);
            return "redirect:/jobs?error=server_error";
        }
    }

    @PostMapping("/{id}")
    public String updateJob(@PathVariable String id,
                            @Valid @ModelAttribute("job") JobDto jobDto,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.job", result);
            redirectAttributes.addFlashAttribute("job", jobDto);
            return "redirect:/jobs/" + id + "/edit?error=validation";
        }

        try {
            jobDto.setId(id);
            JobDto updatedJob = jobService.updateJob(jobDto.getId(), jobDto);
            redirectAttributes.addFlashAttribute("successMessage", "Job updated successfully!");
            return "redirect:/jobs/" + updatedJob.getId();
        } catch (Exception e) {
            log.error("Error updating job - ID: " + id, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating job: " + e.getMessage());
            return "redirect:/jobs/" + id + "/edit?error=server";
        }
    }

    @GetMapping("/{id}/share")
    public String shareJob(@PathVariable String id, Model model) throws UnsupportedEncodingException {
        try {
            JobDto job = jobService.getJobById(id);
            if (job == null) {
                log.warn("Job not found for sharing - ID: {}", id);
                return "redirect:/jobs?error=not_found";
            }

            // Generate shareable links
            String baseUrl = "https://yourdomain.com";
            String jobUrl = baseUrl + "/jobs/" + id;
            String shareText = "Check out this job: " + job.getTitle() + " at " + job.getCompanyName();

            // Encode URLs for sharing
            String encodedShareText = URLEncoder.encode(shareText, StandardCharsets.UTF_8.toString());
            String encodedJobTitle = URLEncoder.encode(job.getTitle(), StandardCharsets.UTF_8.toString());
            String encodedJobUrl = URLEncoder.encode(jobUrl, StandardCharsets.UTF_8.toString());

            // Pre-construct sharing URLs
            String linkedInUrl = String.format("https://www.linkedin.com/sharing/share-offsite/?url=%s", encodedJobUrl);
            String twitterUrl = String.format("https://twitter.com/intent/tweet?text=%s&url=%s", encodedShareText, encodedJobUrl);
            String emailUrl = String.format("mailto:?subject=Job Opportunity: %s&body=%s%n%n%s",
                    encodedJobTitle, encodedShareText, jobUrl);
            String whatsappUrl = String.format("https://wa.me/?text=%s %s", encodedShareText, encodedJobUrl);

            model.addAttribute("job", job);
            model.addAttribute("shareLink", jobUrl);
            model.addAttribute("shareText", shareText);
            model.addAttribute("linkedInUrl", linkedInUrl);
            model.addAttribute("twitterUrl", twitterUrl);
            model.addAttribute("emailUrl", emailUrl);
            model.addAttribute("whatsappUrl", whatsappUrl);

            return "jobs/share";
        } catch (Exception e) {
            log.error("Error sharing job - ID: " + id, e);
            return "redirect:/jobs/" + id + "?error=share_error";
        }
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


    @GetMapping("/confirmation")
    public String showConfirmationPage(@RequestParam String jobId, Model model) {
        try {
            JobDto job = jobService.getJobById(jobId);
            if (job == null) {
                log.warn("Job not found with ID: {}", jobId);
                return "redirect:/jobs?error=not_found";
            }

            model.addAttribute("job", job);
            model.addAttribute("formattedDate", formatDate(job.getPostedDate()));
            model.addAttribute("jobUrl", "/jobs/" + job.getId());

            return "jobs/post-confirmation";
        } catch (Exception e) {
            log.error("Error showing job confirmation", e);
            return "redirect:/jobs?error=server_error";
        }
    }

    private String formatDate(LocalDateTime date) {
        if (date == null) return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy 'at' h:mm a");
        return date.format(formatter);
    }

    @GetMapping("/test-email")
    @ResponseBody
    public String testEmail() {
        try {
            log.info("Sending test email...");
            // Call the method with the correct number of arguments
            // The method expects: (to, recipientName, jobTitle, jobUrl)
            emailService.sendJobNotificationEmail(
                    "jagadeeshwarrao.k@gmail.com",  // to
                    "Test User",                    // recipientName
                    "Test Job Notification",
                    "Test job description",// jobTitle
                    "/jobs/1"                      // jobUrl
            );
            return "Test email sent successfully! Check your email inbox.";
        } catch (Exception e) {
            log.error("Failed to send test email", e);
            return "Failed to send test email: " + e.getMessage() + ". Please check server logs for more details.";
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
