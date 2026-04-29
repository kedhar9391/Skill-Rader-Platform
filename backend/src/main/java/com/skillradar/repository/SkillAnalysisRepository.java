package com.skillradar.repository;

import com.skillradar.model.SkillAnalysis;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SkillAnalysisRepository extends MongoRepository<SkillAnalysis, String> {
    Optional<SkillAnalysis> findByUserId(String userId);
    Optional<SkillAnalysis> findByUsername(String username);
}
