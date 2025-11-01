package com.job.portal.service.impl;

import com.job.portal.dto.JobDto;
import com.job.portal.dto.SubscriptionDto;
import com.job.portal.exception.ResourceAlreadyExistsException;
import com.job.portal.exception.ResourceNotFoundException;
import java.util.UUID;
import com.job.portal.exception.ResourceNotFoundException;
import com.job.portal.model.Subscription;
import com.job.portal.repository.SubscriptionRepository;
import com.job.portal.service.EmailService;
import com.job.portal.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final ModelMapper modelMapper;
    private final EmailService emailService;

    @Override
    @Transactional
    public SubscriptionDto createSubscription(SubscriptionDto subscriptionDto) {
        log.info("Creating new subscription for email: {}", subscriptionDto.getEmail());
        
        // Check if email already exists
        subscriptionRepository.findByEmail(subscriptionDto.getEmail())
                .ifPresent(s -> {
                    throw new ResourceAlreadyExistsException("Subscription already exists with email: " + subscriptionDto.getEmail());
                });
        
        Subscription subscription = convertToEntity(subscriptionDto);
        subscription.setId(UUID.randomUUID().toString());
        subscription.setVerificationToken(UUID.randomUUID().toString());
        subscription.setIsActive(true);
        subscription.setIsVerified(false);
        subscription.setCreatedAt(LocalDateTime.now());
        subscription.setUpdatedAt(LocalDateTime.now());
        
        Subscription savedSubscription = subscriptionRepository.save(subscription);
        log.info("Created subscription with id: {}", savedSubscription.getId());
        
        // Send verification email
        sendVerificationEmail(convertToDto(savedSubscription));
        
        return convertToDto(savedSubscription);
    }

    @Override
    @Transactional
    public SubscriptionDto verifySubscription(String token) {
        log.info("Verifying subscription with token: {}", token);
        Subscription subscription = subscriptionRepository.findByVerificationToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid verification token"));
        
        subscription.setIsVerified(true);
        subscription.setVerificationToken(null);
        subscription.setUpdatedAt(LocalDateTime.now());
        
        Subscription verifiedSubscription = subscriptionRepository.save(subscription);
        log.info("Verified subscription with id: {}", verifiedSubscription.getId());
        
        return convertToDto(verifiedSubscription);
    }

    @Override
    public SubscriptionDto getSubscriptionById(String id) {
        log.info("Fetching subscription with id: {}", id);
        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        return convertToDto(subscription);
    }

    @Override
    public SubscriptionDto getSubscriptionByEmail(String email) {
        log.info("Fetching subscription with email: {}", email);
        Subscription subscription = subscriptionRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with email: " + email));
        return convertToDto(subscription);
    }

    @Override
    public List<SubscriptionDto> getAllSubscriptions() {
        log.info("Fetching all subscriptions");
        return subscriptionRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<SubscriptionDto> getActiveSubscriptions() {
        log.info("Fetching all active subscriptions");
        return subscriptionRepository.findByIsActiveTrueAndIsVerifiedTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SubscriptionDto updateSubscription(String id, SubscriptionDto subscriptionDto) {
        log.info("Updating subscription with id: {}", id);
        
        Subscription existingSubscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + id));
        
        // Check if email is being changed and if the new email already exists
        if (!existingSubscription.getEmail().equals(subscriptionDto.getEmail()) &&
                subscriptionRepository.findByEmail(subscriptionDto.getEmail()).isPresent()) {
            throw new ResourceAlreadyExistsException("Email already in use: " + subscriptionDto.getEmail());
        }
        
        // Update fields
        existingSubscription.setEmail(subscriptionDto.getEmail());
        existingSubscription.setName(subscriptionDto.getName());
        existingSubscription.setKeywords(subscriptionDto.getKeywords());
        existingSubscription.setLocations(subscriptionDto.getLocations());
        existingSubscription.setFrequency(subscriptionDto.getFrequency());
        existingSubscription.setIsActive(subscriptionDto.getIsActive());
        existingSubscription.setUpdatedAt(LocalDateTime.now());
        
        Subscription updatedSubscription = subscriptionRepository.save(existingSubscription);
        log.info("Updated subscription with id: {}", id);
        
        return convertToDto(updatedSubscription);
    }

    @Override
    @Transactional
    public void deleteSubscription(String id) {
        log.info("Deleting subscription with id: {}", id);
        if (!subscriptionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Subscription not found with id: " + id);
        }
        subscriptionRepository.deleteById(id);
        log.info("Deleted subscription with id: {}", id);
    }

    @Override
    @Transactional
    public void unsubscribe(String email) {
        log.info("Unsubscribing email: {}", email);
        Subscription subscription = subscriptionRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with email: " + email));
        
        subscription.setIsActive(false);
        subscription.setUpdatedAt(LocalDateTime.now());
        
        subscriptionRepository.save(subscription);
        log.info("Unsubscribed email: {}", email);
    }

    @Override
    public List<SubscriptionDto> findMatchingSubscriptions(List<String> keywords, List<String> locations) {
        log.info("Finding subscriptions matching keywords: {} and locations: {}", keywords, locations);
        
        if ((keywords == null || keywords.isEmpty()) && (locations == null || locations.isEmpty())) {
            return getActiveSubscriptions();
        }
        
        if (keywords != null && !keywords.isEmpty() && (locations == null || locations.isEmpty())) {
            return subscriptionRepository.findByKeywordsInAndIsActiveTrueAndIsVerifiedTrue(keywords).stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        }
        
        if ((keywords == null || keywords.isEmpty()) && locations != null && !locations.isEmpty()) {
            return subscriptionRepository.findByLocationsInAndIsActiveTrueAndIsVerifiedTrue(locations).stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
        }
        
        // Both keywords and locations are provided
        return subscriptionRepository.findByKeywordsInAndLocationsInAndIsActiveTrueAndIsVerifiedTrue(keywords, locations).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void sendVerificationEmail(SubscriptionDto subscriptionDto) {
        log.info("Sending verification email to: {}", subscriptionDto.getEmail());
        
        // Generate a verification token (you might want to use a more secure method in production)
        String token = UUID.randomUUID().toString();
        
        // Create verification URL (replace with your actual verification endpoint)
        String verificationLink = "http://your-application-url/api/subscriptions/verify?token=" + token;
        
        log.info("Verification link for {}: {}", subscriptionDto.getEmail(), verificationLink);
        
        // Store the token with the subscription (you'll need to add this to your Subscription entity)
        Subscription subscription = subscriptionRepository.findByEmail(subscriptionDto.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with email: " + subscriptionDto.getEmail()));
        subscription.setVerificationToken(token);
        subscriptionRepository.save(subscription);
        
        // Send the verification email
        emailService.sendVerificationEmail(subscriptionDto.getEmail(), verificationLink);
    }
    @Override
    public SubscriptionDto convertToDto(Subscription subscription) {
        return modelMapper.map(subscription, SubscriptionDto.class);
    }
    
    @Override
    @Transactional
    public void updateLastSentTimestamp(String subscriptionId) {
        log.debug("Updating last notification timestamp for subscription: {}", subscriptionId);
        subscriptionRepository.findById(subscriptionId).ifPresent(subscription -> {
            subscription.setLastNotifiedAt(LocalDateTime.now());
            subscription.setUpdatedAt(LocalDateTime.now());
            subscriptionRepository.save(subscription);
        });
    }

    @Override
    public List<JobDto> findMatchingJobsForSubscription(SubscriptionDto subscriptionDto) {
        return List.of();
    }
    private Subscription convertToEntity(SubscriptionDto subscriptionDto) {
        return modelMapper.map(subscriptionDto, Subscription.class);
    }
}
