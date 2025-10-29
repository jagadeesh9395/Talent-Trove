package com.job.portal.controller;

import com.job.portal.dto.SubscriptionDto;
import com.job.portal.model.ExperienceLevel;
import com.job.portal.model.JobType;
import com.job.portal.model.NotificationFrequency;
import com.job.portal.service.SubscriptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subscriptions")
public class WebSubscriptionController {

    private final SubscriptionService subscriptionService;

    public WebSubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/new")
    public String showSubscriptionForm(Model model) {
        if (!model.containsAttribute("subscriptionDto")) {
            SubscriptionDto subscriptionDto = new SubscriptionDto();
            subscriptionDto.setFrequency(NotificationFrequency.DAILY.name());
            model.addAttribute("subscriptionDto", subscriptionDto);
        }

        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("experienceLevels", ExperienceLevel.values());
        model.addAttribute("frequencies", NotificationFrequency.values());
        return "subscription/subscribe";
    }

    @PostMapping
    public String createSubscription(
            @ModelAttribute("subscriptionDto") SubscriptionDto subscriptionDto,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        System.out.println("Form submitted with data: " + subscriptionDto);

        // Basic validation
        if (subscriptionDto.getEmail() == null || subscriptionDto.getEmail().trim().isEmpty()) {
            result.rejectValue("email", "email.required", "Email is required");
        } else if (!subscriptionDto.getEmail().contains("@")) {
            result.rejectValue("email", "email.invalid", "Please enter a valid email address");
        }

        if (subscriptionDto.getName() == null || subscriptionDto.getName().trim().isEmpty()) {
            result.rejectValue("name", "name.required", "Name is required");
        }

        if (result.hasErrors()) {
            System.out.println("Form has errors: " + result.getAllErrors());
            result.getAllErrors().forEach(error -> System.out.println(error.getDefaultMessage()));
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.subscriptionDto", result);
            redirectAttributes.addFlashAttribute("subscriptionDto", subscriptionDto);
            return "redirect:/subscriptions/new";
        }

        try {
            // Set default frequency if not set
            if (subscriptionDto.getFrequency() == null) {
                subscriptionDto.setFrequency(NotificationFrequency.DAILY.name());
            }

            subscriptionService.createSubscription(subscriptionDto);
            redirectAttributes.addFlashAttribute("successMessage", "Your job alert has been created successfully!");
            return "redirect:/subscriptions/confirmation";
        } catch (Exception e) {
            System.err.println("Error creating subscription: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "An error occurred: " + e.getMessage());
            redirectAttributes.addFlashAttribute("subscriptionDto", subscriptionDto);
            return "redirect:/subscriptions/new";
        }
    }

    @GetMapping("/confirmation")
    public String showConfirmationPage() {
        return "subscription/confirmation";
    }
}