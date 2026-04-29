package com.skillradar.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Document(collection = "skill_analysis")
public class SkillAnalysis {

    @Id
    private String id;

    private String userId;
    private String username;

    // Core skill scores (0-100)
    private double frontendScore;
    private double backendScore;
    private double devopsScore;
    private double databaseScore;
    private double dsaScore;
    private double consistencyScore;
    private double overallScore;

    // Language breakdown
    private Map<String, Integer> languageDistribution;
    private List<String> topLanguages;

    // Stats
    private int totalRepos;
    private int totalStars;
    private int totalForks;
    private int totalCommits;
    private int activeReposLast6Months;

    // Insights
    private List<String> strengths;
    private List<String> weaknesses;
    private List<String> recommendations;

    // Job role matching
    private List<JobRoleMatch> jobRoleMatches;

    private LocalDateTime analyzedAt;

    public SkillAnalysis() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public double getFrontendScore() { return frontendScore; }
    public void setFrontendScore(double frontendScore) { this.frontendScore = frontendScore; }
    public double getBackendScore() { return backendScore; }
    public void setBackendScore(double backendScore) { this.backendScore = backendScore; }
    public double getDevopsScore() { return devopsScore; }
    public void setDevopsScore(double devopsScore) { this.devopsScore = devopsScore; }
    public double getDatabaseScore() { return databaseScore; }
    public void setDatabaseScore(double databaseScore) { this.databaseScore = databaseScore; }
    public double getDsaScore() { return dsaScore; }
    public void setDsaScore(double dsaScore) { this.dsaScore = dsaScore; }
    public double getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(double consistencyScore) { this.consistencyScore = consistencyScore; }
    public double getOverallScore() { return overallScore; }
    public void setOverallScore(double overallScore) { this.overallScore = overallScore; }
    public Map<String, Integer> getLanguageDistribution() { return languageDistribution; }
    public void setLanguageDistribution(Map<String, Integer> languageDistribution) { this.languageDistribution = languageDistribution; }
    public List<String> getTopLanguages() { return topLanguages; }
    public void setTopLanguages(List<String> topLanguages) { this.topLanguages = topLanguages; }
    public int getTotalRepos() { return totalRepos; }
    public void setTotalRepos(int totalRepos) { this.totalRepos = totalRepos; }
    public int getTotalStars() { return totalStars; }
    public void setTotalStars(int totalStars) { this.totalStars = totalStars; }
    public int getTotalForks() { return totalForks; }
    public void setTotalForks(int totalForks) { this.totalForks = totalForks; }
    public int getTotalCommits() { return totalCommits; }
    public void setTotalCommits(int totalCommits) { this.totalCommits = totalCommits; }
    public int getActiveReposLast6Months() { return activeReposLast6Months; }
    public void setActiveReposLast6Months(int activeReposLast6Months) { this.activeReposLast6Months = activeReposLast6Months; }
    public List<String> getStrengths() { return strengths; }
    public void setStrengths(List<String> strengths) { this.strengths = strengths; }
    public List<String> getWeaknesses() { return weaknesses; }
    public void setWeaknesses(List<String> weaknesses) { this.weaknesses = weaknesses; }
    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
    public List<JobRoleMatch> getJobRoleMatches() { return jobRoleMatches; }
    public void setJobRoleMatches(List<JobRoleMatch> jobRoleMatches) { this.jobRoleMatches = jobRoleMatches; }
    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }

    public static class JobRoleMatch {
        private String roleName;
        private double matchPercentage;
        private List<String> missingSkills;
        private String fitLevel; // "Excellent", "Good", "Fair", "Poor"

        public JobRoleMatch() {}

        public JobRoleMatch(String roleName, double matchPercentage, List<String> missingSkills, String fitLevel) {
            this.roleName = roleName;
            this.matchPercentage = matchPercentage;
            this.missingSkills = missingSkills;
            this.fitLevel = fitLevel;
        }

        public String getRoleName() { return roleName; }
        public void setRoleName(String roleName) { this.roleName = roleName; }
        public double getMatchPercentage() { return matchPercentage; }
        public void setMatchPercentage(double matchPercentage) { this.matchPercentage = matchPercentage; }
        public List<String> getMissingSkills() { return missingSkills; }
        public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
        public String getFitLevel() { return fitLevel; }
        public void setFitLevel(String fitLevel) { this.fitLevel = fitLevel; }
    }
}
