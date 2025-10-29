package com.job.portal.config;

import com.job.portal.model.Job;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.data.mongodb.core.index.TextIndexDefinition;

@Configuration
public class MongoConfig {

    @Bean
    public MongoTemplate mongoTemplate(MongoDatabaseFactory mongoDbFactory) {
        MongoTemplate mongoTemplate = new MongoTemplate(mongoDbFactory);
        ensureIndexes(mongoTemplate);
        return mongoTemplate;
    }

    private void ensureIndexes(MongoTemplate mongoTemplate) {
        // Get index operations for Job collection
        IndexOperations jobIndexOps = mongoTemplate.indexOps(Job.class);
        
        // Drop existing indexes to avoid conflicts
        try {
            jobIndexOps.dropIndex("job_search_idx");
        } catch (Exception e) {
            // Ignore if index doesn't exist
        }
        try {
            jobIndexOps.dropIndex("text_search_idx");
        } catch (Exception e) {
            // Ignore if index doesn't exist
        }
        try {
            jobIndexOps.dropIndex("query_performance_idx");
        } catch (Exception e) {
            // Ignore if index doesn't exist
        }

        // Create text index for searchable fields
        TextIndexDefinition textIndex = new TextIndexDefinition.TextIndexDefinitionBuilder()
                .onField("title", 2.0f)
                .onField("description", 1.0f)
                .onField("skills", 1.5f)
                .onField("location", 1.2f)
                .named("text_search_idx")
                .build();
        jobIndexOps.ensureIndex(textIndex);

        // Create compound index for common query patterns
        CompoundIndexDefinition compoundIndex = (CompoundIndexDefinition) new CompoundIndexDefinition(
                new org.bson.Document()
                        .append("isActive", 1)
                        .append("location", 1)
                        .append("minSalary", 1)
                        .append("postedDate", -1)
        ).named("query_performance_idx");
        jobIndexOps.createIndex(compoundIndex);

        // Create indexes for frequently queried fields
        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("title", org.springframework.data.domain.Sort.Direction.ASC)
                        .named("title_idx")
        );

        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("location", org.springframework.data.domain.Sort.Direction.ASC)
                        .named("location_idx")
        );

        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("companyName", org.springframework.data.domain.Sort.Direction.ASC)
                        .named("company_name_idx")
        );

        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("employmentType", org.springframework.data.domain.Sort.Direction.ASC)
                        .named("employment_type_idx")
        );

        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("salaryMin", org.springframework.data.domain.Sort.Direction.ASC)
                        .named("salary_min_idx")
        );

        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("salaryMax", org.springframework.data.domain.Sort.Direction.ASC)
                        .named("salary_max_idx")
        );

        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("postedDate", org.springframework.data.domain.Sort.Direction.DESC)
                        .named("posted_date_idx")
        );

        // Create TTL index for expired jobs (30 days after expiry date)
        jobIndexOps.createIndex(
                new org.springframework.data.mongodb.core.index.Index()
                        .on("expiryDate", org.springframework.data.domain.Sort.Direction.ASC)
                        .expire(0)
                        .named("expiry_date_ttl_idx")
        );

        // Text and compound indexes are already created above with ensureIndex()
    }
}
