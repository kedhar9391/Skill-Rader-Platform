package com.skillradar.service;

import com.skillradar.model.Repository;
import com.skillradar.model.SkillAnalysis;
import com.skillradar.model.User;
import com.skillradar.repository.RepositoryRepo;
import com.skillradar.repository.SkillAnalysisRepository;
import com.skillradar.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AnalysisOrchestrationService {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisOrchestrationService.class);

    @Autowired
    private GitHubService gitHubService;

    @Autowired
    private SkillAnalysisService skillAnalysisService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RepositoryRepo repositoryRepo;

    @Autowired
    private SkillAnalysisRepository skillAnalysisRepository;

    public SkillAnalysis analyzeUser(String username) {
        logger.info("Starting full analysis for user: {}", username);

        // 1. Fetch GitHub profile
        User user = gitHubService.fetchUserProfile(username);

        // 2. Save/update user
        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            user.setId(existingUser.get().getId());
        }
        user = userRepository.save(user);
        final String userId = user.getId();

        // 3. Fetch and save repositories
        repositoryRepo.deleteByUserId(userId);
        List<Repository> repos = gitHubService.fetchRepositories(username, userId);
        repositoryRepo.saveAll(repos);
        logger.info("Saved {} repositories for user {}", repos.size(), username);

        // 4. Run skill analysis
        SkillAnalysis analysis = skillAnalysisService.analyze(user, repos);

        // 5. Save/update analysis
        Optional<SkillAnalysis> existingAnalysis = skillAnalysisRepository.findByUserId(userId);
        if (existingAnalysis.isPresent()) {
            analysis.setId(existingAnalysis.get().getId());
        }
        analysis = skillAnalysisRepository.save(analysis);
        logger.info("Analysis complete for user: {} | Overall Score: {}", username, analysis.getOverallScore());

        return analysis;
    }

    public SkillAnalysis getAnalysis(String username) {
        return skillAnalysisRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("No analysis found for username: " + username + ". Please analyze first."));
    }

    public User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    public List<Repository> getRepositories(String username) {
        User user = getUser(username);
        return repositoryRepo.findByUserId(user.getId());
    }
}
