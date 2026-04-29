package com.skillradar.service;

import com.skillradar.model.Repository;
import com.skillradar.model.User;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class GitHubService {

    private static final Logger logger = LoggerFactory.getLogger(GitHubService.class);
    private static final DateTimeFormatter GH_FORMATTER = DateTimeFormatter.ISO_DATE_TIME;

    @Value("${github.api.base-url}")
    private String baseUrl;

    @Value("${github.api.token:}")
    private String token;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/vnd.github.v3+json");
        headers.set("User-Agent", "SkillRadarPlatform/1.0");
        if (token != null && !token.isBlank()) {
            headers.set("Authorization", "Bearer " + token);
        }
        return headers;
    }

    private JsonNode fetchJson(String url) {
        try {
            HttpEntity<String> entity = new HttpEntity<>(buildHeaders());
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            return objectMapper.readTree(response.getBody());
        } catch (HttpClientErrorException e) {
            logger.error("GitHub API error for URL {}: {} - {}", url, e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("GitHub API error: " + e.getStatusCode() + " - " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error fetching from GitHub API: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch data from GitHub: " + e.getMessage());
        }
    }

    public User fetchUserProfile(String username) {
        logger.info("Fetching GitHub profile for: {}", username);
        String url = baseUrl + "/users/" + username;
        JsonNode data = fetchJson(url);

        User user = new User();
        user.setUsername(data.path("login").asText());
        user.setGithubId(data.path("id").asText());
        user.setName(data.path("name").asText(data.path("login").asText()));
        user.setBio(data.path("bio").asText(""));
        user.setAvatarUrl(data.path("avatar_url").asText());
        user.setProfileUrl(data.path("html_url").asText());
        user.setLocation(data.path("location").asText(""));
        user.setCompany(data.path("company").asText(""));
        user.setBlog(data.path("blog").asText(""));
        user.setFollowers(data.path("followers").asInt(0));
        user.setFollowing(data.path("following").asInt(0));
        user.setPublicRepos(data.path("public_repos").asInt(0));
        user.setPublicGists(data.path("public_gists").asInt(0));

        String createdAt = data.path("created_at").asText("");
        if (!createdAt.isBlank()) {
            user.setGithubCreatedAt(LocalDateTime.parse(createdAt, GH_FORMATTER));
        }
        user.setLastAnalyzed(LocalDateTime.now());
        return user;
    }

    public List<Repository> fetchRepositories(String username, String userId) {
        logger.info("Fetching repositories for: {}", username);
        List<Repository> repos = new ArrayList<>();
        int page = 1;
        int perPage = 100;

        while (true) {
            String url = baseUrl + "/users/" + username + "/repos?per_page=" + perPage + "&page=" + page + "&sort=updated";
            JsonNode data = fetchJson(url);

            if (!data.isArray() || data.size() == 0) break;

            for (JsonNode repoNode : data) {
                Repository repo = mapRepository(repoNode, userId);
                repos.add(repo);
            }

            if (data.size() < perPage) break;
            page++;
        }

        logger.info("Fetched {} repositories for {}", repos.size(), username);
        return repos;
    }

    private Repository mapRepository(JsonNode node, String userId) {
        Repository repo = new Repository();
        repo.setUserId(userId);
        repo.setRepoName(node.path("name").asText());
        repo.setDescription(node.path("description").asText(""));
        repo.setLanguage(node.path("language").asText(""));
        repo.setStars(node.path("stargazers_count").asInt(0));
        repo.setForks(node.path("forks_count").asInt(0));
        repo.setSize(node.path("size").asInt(0));
        repo.setFork(node.path("fork").asBoolean(false));
        repo.setRepoUrl(node.path("html_url").asText());

        // Topics
        List<String> topics = new ArrayList<>();
        JsonNode topicsNode = node.path("topics");
        if (topicsNode.isArray()) {
            topicsNode.forEach(t -> topics.add(t.asText()));
        }
        repo.setTopics(topics);

        String updatedAt = node.path("updated_at").asText("");
        if (!updatedAt.isBlank()) {
            repo.setUpdatedAt(LocalDateTime.parse(updatedAt, GH_FORMATTER));
        }
        String createdAt = node.path("created_at").asText("");
        if (!createdAt.isBlank()) {
            repo.setCreatedAt(LocalDateTime.parse(createdAt, GH_FORMATTER));
        }

        // Approximate commits using size (real commits need extra API call)
        repo.setCommits(estimateCommits(node));
        return repo;
    }

    public int fetchCommitCount(String username, String repoName) {
        try {
            // Use contributors endpoint to get commit count for the user
            String url = baseUrl + "/repos/" + username + "/" + repoName + "/contributors";
            JsonNode data = fetchJson(url);
            if (data.isArray()) {
                for (JsonNode contributor : data) {
                    if (username.equalsIgnoreCase(contributor.path("login").asText())) {
                        return contributor.path("contributions").asInt(0);
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Could not fetch commits for {}/{}: {}", username, repoName, e.getMessage());
        }
        return 0;
    }

    private int estimateCommits(JsonNode repoNode) {
        // Rough estimate based on size and open_issues (better than nothing without extra API call)
        int size = repoNode.path("size").asInt(0);
        if (size == 0) return 0;
        if (size < 100) return 5;
        if (size < 500) return 15;
        if (size < 2000) return 40;
        if (size < 10000) return 100;
        return 200;
    }
}
