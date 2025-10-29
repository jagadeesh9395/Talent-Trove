package com.job.portal.controller;

import com.job.portal.dto.SubscriptionDto;
import com.job.portal.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@Tag(name = "Subscriptions", description = "APIs for managing job subscriptions")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @Autowired
    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    @Operation(summary = "Create a new job alert subscription")
    public ResponseEntity<SubscriptionDto> createSubscription(
            @Valid @RequestBody SubscriptionDto subscriptionDto) {
        SubscriptionDto createdSubscription = subscriptionService.createSubscription(subscriptionDto);
        return new ResponseEntity<>(createdSubscription, HttpStatus.CREATED);
    }

    @GetMapping("/verify")
    @Operation(summary = "Verify email subscription")
    public ResponseEntity<SubscriptionDto> verifySubscription(
            @RequestParam String token) {
        SubscriptionDto verifiedSubscription = subscriptionService.verifySubscription(token);
        return ResponseEntity.ok(verifiedSubscription);
    }

    @GetMapping
    @Operation(summary = "Get all subscriptions (admin only)")
    public ResponseEntity<List<SubscriptionDto>> getAllSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active subscriptions")
    public ResponseEntity<List<SubscriptionDto>> getActiveSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getActiveSubscriptions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get subscription by ID")
    public ResponseEntity<SubscriptionDto> getSubscriptionById(@PathVariable String id) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionById(id));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get subscription by email")
    public ResponseEntity<SubscriptionDto> getSubscriptionByEmail(@PathVariable String email) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionByEmail(email));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update subscription")
    public ResponseEntity<SubscriptionDto> updateSubscription(
            @PathVariable String id,
            @Valid @RequestBody SubscriptionDto subscriptionDto) {
        return ResponseEntity.ok(subscriptionService.updateSubscription(id, subscriptionDto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete subscription (admin only)")
    public ResponseEntity<Void> deleteSubscription(@PathVariable String id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/unsubscribe")
    @Operation(summary = "Unsubscribe from job alerts")
    public ResponseEntity<Void> unsubscribe(@RequestParam String email) {
        subscriptionService.unsubscribe(email);
        return ResponseEntity.noContent().build();
    }
}
