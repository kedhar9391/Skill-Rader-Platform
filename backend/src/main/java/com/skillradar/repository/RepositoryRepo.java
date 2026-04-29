package com.skillradar.repository;

import com.skillradar.model.Repository;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@org.springframework.stereotype.Repository
public interface RepositoryRepo extends MongoRepository<Repository, String> {
    List<Repository> findByUserId(String userId);
    void deleteByUserId(String userId);
}
