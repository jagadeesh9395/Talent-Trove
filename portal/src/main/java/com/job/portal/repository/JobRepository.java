package com.job.portal.repository;

import com.job.portal.model.Job;
import com.job.portal.repository.projection.LocationProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends MongoRepository<Job, String> {

    @Query(value = "{'location': {$ne: null}}", fields = "{'location': 1}")
    List<Job> findDistinctLocations();

    @Query("{$or: [{'title': {$regex: ?0, $options: 'i'}}, {'description': {$regex: ?1, $options: 'i'}}]}")
    Page<Job> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String title, String description, Pageable pageable);

    @Query(value = "{'isActive': true}", sort = "{'postedDate': -1}")
    Page<Job> findByIsActiveTrueOrderByPostedDateDesc(Pageable pageable);

    // For location autocomplete
    @Query(value = "{'location': {$regex: ?0, $options: 'i'}, 'isActive': true}", fields = "{'location': 1, '_id': 0}")
    List<LocationProjection> findDistinctLocations(String locationPrefix);

    @Query(value = "{'isActive': true}", fields = "{'location': 1, '_id': 0}")
    List<LocationProjection> findAllDistinctLocations();

    // For similar jobs
    @Query("{'skillsRequired': {$in: ?0}, 'isActive': true, '_id': {$ne: ?1}}")
    Page<Job> findSimilarJobs(List<String> skills, String excludeJobId, Pageable pageable);

    // For company search with pagination
    @Query("{'companyName': {$regex: ?0, $options: 'i'}, 'isActive': true}")
    Page<Job> findByCompanyNameIgnoreCaseAndIsActiveTrue(String companyName, Pageable pageable);

    // For location search with pagination
    @Query("{'location': {$regex: ?0, $options: 'i'}, 'isActive': true}")
    Page<Job> findByLocationIgnoreCaseAndIsActiveTrue(String location, Pageable pageable);

    // For skills search with pagination
    @Query("{'skillsRequired': {$in: ?0}, 'isActive': true}")
    Page<Job> findBySkillsRequiredInAndIsActiveTrue(List<String> skills, Pageable pageable);

    // For employment type with pagination
    @Query("{'employmentType': ?0, 'isActive': true}")
    Page<Job> findByEmploymentTypeAndIsActiveTrue(String employmentType, Pageable pageable);

    // For experience level with pagination
    @Query("{'experienceLevel': ?0, 'isActive': true}")
    Page<Job> findByExperienceLevelAndIsActiveTrue(String experienceLevel, Pageable pageable);

    // For remote jobs with pagination
    @Query("{'isRemote': true, 'isActive': true}")
    Page<Job> findByIsRemoteTrueAndIsActiveTrue(Pageable pageable);

    // For jobs posted by user with pagination
    @Query("{'postedBy': ?0, 'isActive': true}")
    Page<Job> findByPostedByAndIsActiveTrue(String postedBy, Pageable pageable);

    // For job recommendations
    @Query("{'skillsRequired': {$in: ?0}, 'isActive': true, '_id': {$ne: ?1}}")
    List<Job> findRecommendedJobs(List<String> skills, String excludeJobId, Pageable pageable);

    // For job alerts
    @Query("{'isActive': true, 'postedDate': {$gte: ?0}}")
    List<Job> findNewJobsSince(java.util.Date since);

    // Basic CRUD operations with pagination and sorting
    @Query(value = "{'isActive': true}", sort = "{'postedDate': -1}")
    List<Job> findByIsActiveTrueOrderByPostedDateDesc();

    @Query("{'_id': ?0, 'isActive': true}")
    Optional<Job> findByIdAndIsActiveTrue(String id);

    // Count operations
    @Query(value = "{'isActive': true}", count = true)
    long countByIsActiveTrue();
    
    @Query("""
    {
        'isActive': true,
        'postedDate': { $gte: ?3 },
        '$and': [
            { '$or': [
                { 'keywords': { '$in': ?0, '$exists': true, '$not': { '$size': 0 } } },
                { 'keywords': { '$exists': false } },
                { 'keywords': { '$size': 0 } }
            ]},
            { '$or': [
                { 'location': { '$in': ?1, '$exists': true, '$not': { '$size': 0 } } },
                { 'location': { '$exists': false } },
                { 'location': { '$size': 0 } }
            ]},
            { '$or': [
                { 'jobType': { '$in': ?2, '$exists': true, '$not': { '$size': 0 } } },
                { 'jobType': { '$exists': false } },
                { 'jobType': { '$size': 0 } }
            ]}
        ]
    }
    """)
    List<Job> findNewJobsForSubscription(
        List<String> keywords,
        List<String> locations,
        List<String> jobTypes,
        LocalDateTime since
    );
}