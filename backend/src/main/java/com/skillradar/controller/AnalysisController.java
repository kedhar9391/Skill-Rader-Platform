package com.skillradar.controller;

import com.skillradar.model.Repository;
import com.skillradar.model.SkillAnalysis;
import com.skillradar.model.User;
import com.skillradar.service.AnalysisOrchestrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class AnalysisController {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisController.class);

    @Autowired
    private AnalysisOrchestrationService orchestrationService;

    /**
     * POST /api/analyze/{username}
     * Full pipeline: fetch GitHub → analyze → persist → return
     */
    @PostMapping("/analyze/{username}")
    public ResponseEntity<?> analyze(@PathVariable String username) {
        try {
            logger.info("Received analyze request for: {}", username);
            SkillAnalysis analysis = orchestrationService.analyzeUser(username);
            return ResponseEntity.ok(analysis);
        } catch (RuntimeException e) {
            logger.error("Analysis failed for {}: {}", username, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage(),
                    "username", username
            ));
        }
    }

    /**
     * GET /api/skills/{username}
     * Get skill scores for a previously analyzed user
     */
    @GetMapping("/skills/{username}")
    public ResponseEntity<?> getSkills(@PathVariable String username) {
        try {
            SkillAnalysis analysis = orchestrationService.getAnalysis(username);
            Map<String, Object> result = new HashMap<>();
            result.put("username", analysis.getUsername());
            result.put("frontendScore", analysis.getFrontendScore());
            result.put("backendScore", analysis.getBackendScore());
            result.put("devopsScore", analysis.getDevopsScore());
            result.put("databaseScore", analysis.getDatabaseScore());
            result.put("dsaScore", analysis.getDsaScore());
            result.put("consistencyScore", analysis.getConsistencyScore());
            result.put("overallScore", analysis.getOverallScore());
            result.put("topLanguages", analysis.getTopLanguages());
            result.put("languageDistribution", analysis.getLanguageDistribution());
            result.put("analyzedAt", analysis.getAnalyzedAt());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/recommendations/{username}
     * Get recommendations and insights
     */
    @GetMapping("/recommendations/{username}")
    public ResponseEntity<?> getRecommendations(@PathVariable String username) {
        try {
            SkillAnalysis analysis = orchestrationService.getAnalysis(username);
            Map<String, Object> result = new HashMap<>();
            result.put("username", analysis.getUsername());
            result.put("strengths", analysis.getStrengths());
            result.put("weaknesses", analysis.getWeaknesses());
            result.put("recommendations", analysis.getRecommendations());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/jobroles/{username}
     * Get job role compatibility
     */
    @GetMapping("/jobroles/{username}")
    public ResponseEntity<?> getJobRoles(@PathVariable String username) {
        try {
            SkillAnalysis analysis = orchestrationService.getAnalysis(username);
            return ResponseEntity.ok(Map.of(
                    "username", analysis.getUsername(),
                    "jobRoleMatches", analysis.getJobRoleMatches()
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/profile/{username}
     * Get user profile info
     */
    @GetMapping("/profile/{username}")
    public ResponseEntity<?> getProfile(@PathVariable String username) {
        try {
            User user = orchestrationService.getUser(username);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/repos/{username}
     * Get repository list
     */
    @GetMapping("/repos/{username}")
    public ResponseEntity<?> getRepos(@PathVariable String username) {
        try {
            List<Repository> repos = orchestrationService.getRepositories(username);
            return ResponseEntity.ok(repos);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/dashboard/{username}
     * All-in-one dashboard data
     */
    @GetMapping("/dashboard/{username}")
    public ResponseEntity<?> getDashboard(@PathVariable String username) {
        try {
            SkillAnalysis analysis = orchestrationService.getAnalysis(username);
            User user = orchestrationService.getUser(username);
            List<Repository> repos = orchestrationService.getRepositories(username);

            Map<String, Object> dashboard = new HashMap<>();
            dashboard.put("profile", user);
            dashboard.put("analysis", analysis);
            dashboard.put("repositories", repos);
            return ResponseEntity.ok(dashboard);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "Skill Radar Platform"));
    }
}
