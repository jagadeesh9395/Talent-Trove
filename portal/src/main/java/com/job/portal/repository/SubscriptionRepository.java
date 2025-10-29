package com.job.portal.repository;

import com.job.portal.model.Subscription;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends MongoRepository<Subscription, String> {
    
    Optional<Subscription> findByEmail(String email);
    
    List<Subscription> findByIsActiveTrue();
    
    List<Subscription> findByIsActiveTrueAndIsVerifiedTrue();
    
    List<Subscription> findByKeywordsInAndIsActiveTrueAndIsVerifiedTrue(List<String> keywords);
    
    List<Subscription> findByLocationsInAndIsActiveTrueAndIsVerifiedTrue(List<String> locations);
    
    List<Subscription> findByKeywordsInAndLocationsInAndIsActiveTrueAndIsVerifiedTrue(List<String> keywords, List<String> locations);
    

    Optional<Subscription> findByVerificationToken(String token);
}
