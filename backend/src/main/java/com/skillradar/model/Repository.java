package com.skillradar.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "repos")
public class Repository {

    @Id
    private String id;

    private String userId;
    private String repoName;
    private String description;
    private String language;
    private int stars;
    private int forks;
    private int size;
    private int commits;
    private boolean isFork;
    private List<String> topics;
    private String repoUrl;
    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;

    public Repository() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getRepoName() { return repoName; }
    public void setRepoName(String repoName) { this.repoName = repoName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public int getForks() { return forks; }
    public void setForks(int forks) { this.forks = forks; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public int getCommits() { return commits; }
    public void setCommits(int commits) { this.commits = commits; }
    public boolean isFork() { return isFork; }
    public void setFork(boolean fork) { isFork = fork; }
    public List<String> getTopics() { return topics; }
    public void setTopics(List<String> topics) { this.topics = topics; }
    public String getRepoUrl() { return repoUrl; }
    public void setRepoUrl(String repoUrl) { this.repoUrl = repoUrl; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
