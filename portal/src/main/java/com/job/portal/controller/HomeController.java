package com.job.portal.controller;

import com.job.portal.dto.JobDto;
import com.job.portal.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final JobService jobService;
    private static final int FEATURED_JOBS_COUNT = 3;

    @Autowired
    public HomeController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // Add empty JobDto for the job posting form
        model.addAttribute("job", new JobDto());
        
        // Get featured jobs (most recent active jobs)
        Pageable pageable = PageRequest.of(0, FEATURED_JOBS_COUNT);
        model.addAttribute("featuredJobs", jobService.getAllJobs(pageable).getContent());
        
        // Add job categories (you might want to replace this with actual categories from your database)
        List<Map<String, Object>> categories = Arrays.asList(
                Map.of("name", "Information Technology", "count", 124),
                Map.of("name", "Healthcare", "count", 89),
                Map.of("name", "Finance", "count", 76),
                Map.of("name", "Education", "count", 54),
                Map.of("name", "Marketing", "count", 67),
                Map.of("name", "Engineering", "count", 92),
                Map.of("name", "Design", "count", 43),
                Map.of("name", "Sales", "count", 81)
        );
        model.addAttribute("categories", categories);
        
        return "index";
    }
}
