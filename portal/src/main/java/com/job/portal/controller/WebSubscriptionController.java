package com.job.portal.controller;

import com.job.portal.dto.SubscriptionDto;
import com.job.portal.model.ExperienceLevel;
import com.job.portal.model.JobType;
import com.job.portal.model.NotificationFrequency;
import com.job.portal.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/subscriptions")
public class WebSubscriptionController {


    private final SubscriptionService subscriptionService;

    @Autowired
    public WebSubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/new")
    public String showSubscriptionForm(Model model) {
        if (!model.containsAttribute("subscriptionDto")) {
            SubscriptionDto subscriptionDto = new SubscriptionDto();
            subscriptionDto.setFrequency(String.valueOf(NotificationFrequency.DAILY));
            model.addAttribute("subscriptionDto", subscriptionDto);
        }

        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("experienceLevels", ExperienceLevel.values());
        model.addAttribute("frequencies", NotificationFrequency.values());

        return "subscription/subscribe";
    }

    @PostMapping
    public String createSubscription(
            @Valid @ModelAttribute("subscriptionDto") SubscriptionDto subscriptionDto,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.subscriptionDto", result);
            redirectAttributes.addFlashAttribute("subscriptionDto", subscriptionDto);
            return "redirect:/subscriptions/new";
        }

        try {
            subscriptionService.createSubscription(subscriptionDto);
            redirectAttributes.addFlashAttribute("successMessage", "Your subscription has been created successfully! Please check your email to verify your subscription.");
            return "redirect:/subscriptions/confirmation";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An error occurred while creating your subscription. Please try again.");
            return "redirect:/subscriptions/new";
        }
    }

    @GetMapping("/verify")
    public String verifySubscription(
            @RequestParam String token,
            RedirectAttributes redirectAttributes) {

        try {
            subscriptionService.verifySubscription(token);
            redirectAttributes.addFlashAttribute("successMessage", "Your email has been verified successfully! You will now receive job alerts based on your preferences.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid or expired verification link. Please try subscribing again.");
        }

        return "redirect:/subscriptions/confirmation";
    }

    @GetMapping("/confirmation")
    public String showConfirmationPage() {
        return "subscription/confirmation";
    }

    @GetMapping("/unsubscribe")
    public String unsubscribe(
            @RequestParam String token,
            RedirectAttributes redirectAttributes) {

        try {
            subscriptionService.unsubscribe(token);
            redirectAttributes.addFlashAttribute("successMessage", "You have been successfully unsubscribed from job alerts.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid or expired unsubscribe link.");
        }

        return "redirect:/subscriptions/confirmation";
    }
}
