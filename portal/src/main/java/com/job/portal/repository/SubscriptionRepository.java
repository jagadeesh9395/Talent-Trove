package com.job.portal.repository;

import com.job.portal.model.Subscription;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

@Repository
public interface SubscriptionRepository extends MongoRepository<Subscription, String> {

    Optional<Subscription> findByEmail(String email);

    List<Subscription> findByIsActiveTrue();

    List<Subscription> findByIsActiveTrueAndIsVerifiedTrue();

    List<Subscription> findByKeywordsInAndIsActiveTrueAndIsVerifiedTrue(List<String> keywords);

    List<Subscription> findByLocationsInAndIsActiveTrueAndIsVerifiedTrue(List<String> locations);

    List<Subscription> findByKeywordsInAndLocationsInAndIsActiveTrueAndIsVerifiedTrue(List<String> keywords, List<String> locations);

    List<Subscription> findByFrequencyAndIsActiveTrueAndIsVerifiedTrue(String frequency);

    Optional<Subscription> findByVerificationToken(String token);

    @Query("{\n        'isActive': true, \n        'isVerified': true,\n        '$and': [\n            { '$or': [\n                { 'keywords': { '$in': ?0 } }, \n                { 'keywords': { '$size': 0 } }\n            ]},\n            { '$or': [\n                { 'locations': { '$in': ?1 } }, \n                { 'locations': { '$size': 0 } }\n            ]},\n            { '$or': [\n                { 'jobTypes': { '$in': ?2 } }, \n                { 'jobTypes': { '$size': 0 } }\n            ]}\n        ]\n    }")
    List<Subscription> findMatchingSubscriptions(
            List<String> keywords,
            List<String> locations,
            List<String> jobTypes
    );

}
