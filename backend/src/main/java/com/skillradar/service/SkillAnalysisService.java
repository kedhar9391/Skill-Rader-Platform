package com.skillradar.service;

import com.skillradar.model.Repository;
import com.skillradar.model.SkillAnalysis;
import com.skillradar.model.SkillAnalysis.JobRoleMatch;
import com.skillradar.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SkillAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(SkillAnalysisService.class);

    // Language → Category mappings
    private static final Set<String> FRONTEND_LANGS = new HashSet<>(Arrays.asList(
            "JavaScript", "TypeScript", "HTML", "CSS", "SCSS", "Sass", "Vue", "Svelte", "Dart", "Elm"
    ));
    private static final Set<String> BACKEND_LANGS = new HashSet<>(Arrays.asList(
            "Java", "Python", "Go", "Rust", "C#", "C++", "C", "Kotlin", "Ruby", "PHP", "Scala", "Elixir", "Haskell", "Perl"
    ));
    private static final Set<String> DEVOPS_LANGS = new HashSet<>(Arrays.asList(
            "Shell", "Dockerfile", "HCL", "Makefile", "PowerShell", "Groovy", "Nix"
    ));
    private static final Set<String> DATABASE_LANGS = new HashSet<>(Arrays.asList(
            "PLSQL", "SQL", "PLpgSQL"
    ));
    private static final Set<String> DSA_LANGS = new HashSet<>(Arrays.asList(
            "C", "C++", "Java", "Python", "JavaScript"
    ));

    // Topic-based signals
    private static final Set<String> FRONTEND_TOPICS = new HashSet<>(Arrays.asList(
            "react", "vue", "angular", "frontend", "ui", "css", "nextjs", "gatsby", "tailwind", "bootstrap", "html", "web"
    ));
    private static final Set<String> BACKEND_TOPICS = new HashSet<>(Arrays.asList(
            "spring", "django", "fastapi", "express", "nestjs", "backend", "api", "microservices", "rest", "graphql", "nodejs", "flask"
    ));
    private static final Set<String> DEVOPS_TOPICS = new HashSet<>(Arrays.asList(
            "docker", "kubernetes", "ci-cd", "devops", "terraform", "aws", "gcp", "azure", "ansible", "helm", "jenkins", "github-actions"
    ));
    private static final Set<String> DATABASE_TOPICS = new HashSet<>(Arrays.asList(
            "mongodb", "mysql", "postgresql", "redis", "database", "sql", "nosql", "elasticsearch", "cassandra"
    ));
    private static final Set<String> DSA_TOPICS = new HashSet<>(Arrays.asList(
            "algorithms", "data-structures", "leetcode", "competitive-programming", "dsa", "sorting", "graph", "dynamic-programming"
    ));

    public SkillAnalysis analyze(User user, List<Repository> repos) {
        logger.info("Analyzing skills for user: {}", user.getUsername());

        SkillAnalysis analysis = new SkillAnalysis();
        analysis.setUserId(user.getId());
        analysis.setUsername(user.getUsername());
        analysis.setAnalyzedAt(LocalDateTime.now());

        // Compute language distribution
        Map<String, Integer> languageDist = computeLanguageDistribution(repos);
        analysis.setLanguageDistribution(languageDist);

        // Top 5 languages
        List<String> topLanguages = languageDist.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        analysis.setTopLanguages(topLanguages);

        // Stats
        int totalStars = repos.stream().mapToInt(Repository::getStars).sum();
        int totalForks = repos.stream().mapToInt(Repository::getForks).sum();
        int totalCommits = repos.stream().mapToInt(Repository::getCommits).sum();
        int activeRepos = (int) repos.stream()
                .filter(r -> r.getUpdatedAt() != null && r.getUpdatedAt().isAfter(LocalDateTime.now().minusMonths(6)))
                .count();

        analysis.setTotalRepos(repos.size());
        analysis.setTotalStars(totalStars);
        analysis.setTotalForks(totalForks);
        analysis.setTotalCommits(totalCommits);
        analysis.setActiveReposLast6Months(activeRepos);

        // Compute skill scores
        double frontendScore = computeCategoryScore(repos, languageDist, FRONTEND_LANGS, FRONTEND_TOPICS);
        double backendScore = computeCategoryScore(repos, languageDist, BACKEND_LANGS, BACKEND_TOPICS);
        double devopsScore = computeCategoryScore(repos, languageDist, DEVOPS_LANGS, DEVOPS_TOPICS);
        double databaseScore = computeCategoryScore(repos, languageDist, DATABASE_LANGS, DATABASE_TOPICS);
        double dsaScore = computeDSAScore(repos, languageDist);
        double consistencyScore = computeConsistencyScore(user, repos, activeRepos, totalCommits);

        analysis.setFrontendScore(frontendScore);
        analysis.setBackendScore(backendScore);
        analysis.setDevopsScore(devopsScore);
        analysis.setDatabaseScore(databaseScore);
        analysis.setDsaScore(dsaScore);
        analysis.setConsistencyScore(consistencyScore);

        double overall = (frontendScore + backendScore + devopsScore + databaseScore + dsaScore + consistencyScore) / 6.0;
        analysis.setOverallScore(round(overall));

        // Generate strengths, weaknesses, recommendations
        Map<String, Double> scores = Map.of(
                "Frontend", frontendScore,
                "Backend", backendScore,
                "DevOps", devopsScore,
                "Database", databaseScore,
                "DSA", dsaScore,
                "Consistency", consistencyScore
        );
        analysis.setStrengths(generateStrengths(scores, user, repos));
        analysis.setWeaknesses(generateWeaknesses(scores, activeRepos, totalCommits));
        analysis.setRecommendations(generateRecommendations(scores, activeRepos, totalCommits, languageDist));

        // Job role matching
        analysis.setJobRoleMatches(matchJobRoles(frontendScore, backendScore, devopsScore, databaseScore, dsaScore));

        return analysis;
    }

    private Map<String, Integer> computeLanguageDistribution(List<Repository> repos) {
        Map<String, Integer> dist = new LinkedHashMap<>();
        for (Repository repo : repos) {
            String lang = repo.getLanguage();
            if (lang != null && !lang.isBlank() && !repo.isFork()) {
                dist.merge(lang, 1, Integer::sum);
            }
        }
        return dist.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));
    }

    private double computeCategoryScore(List<Repository> repos, Map<String, Integer> langDist,
                                         Set<String> targetLangs, Set<String> targetTopics) {
        double score = 0;
        int totalRepos = repos.stream().filter(r -> !r.isFork()).mapToInt(r -> 1).sum();
        if (totalRepos == 0) return 0;

        // Language contribution (up to 50 pts)
        int langRepos = 0;
        for (Map.Entry<String, Integer> entry : langDist.entrySet()) {
            if (targetLangs.contains(entry.getKey())) {
                langRepos += entry.getValue();
            }
        }
        double langRatio = Math.min((double) langRepos / totalRepos, 1.0);
        score += langRatio * 50;

        // Topic signals (up to 30 pts)
        long topicMatches = repos.stream()
                .filter(r -> !r.isFork())
                .flatMap(r -> r.getTopics().stream())
                .filter(t -> targetTopics.contains(t.toLowerCase()))
                .count();
        double topicScore = Math.min(topicMatches * 5.0, 30.0);
        score += topicScore;

        // Stars (up to 10 pts) — indicator of quality
        int catStars = repos.stream()
                .filter(r -> !r.isFork() && targetLangs.contains(r.getLanguage()))
                .mapToInt(Repository::getStars)
                .sum();
        score += Math.min(catStars * 0.5, 10.0);

        // Commit weight (up to 10 pts)
        int catCommits = repos.stream()
                .filter(r -> !r.isFork() && targetLangs.contains(r.getLanguage()))
                .mapToInt(Repository::getCommits)
                .sum();
        score += Math.min(catCommits * 0.05, 10.0);

        return round(Math.min(score, 100));
    }

    private double computeDSAScore(List<Repository> repos, Map<String, Integer> langDist) {
        double score = 0;

        // DSA repos identified by topics/name
        long dsaRepoCount = repos.stream()
                .filter(r -> !r.isFork())
                .filter(r -> {
                    String name = r.getRepoName().toLowerCase();
                    boolean nameMatch = name.contains("dsa") || name.contains("leetcode") || name.contains("algorithm")
                            || name.contains("data-structure") || name.contains("competitive") || name.contains("cp");
                    boolean topicMatch = r.getTopics().stream().anyMatch(t -> DSA_TOPICS.contains(t.toLowerCase()));
                    return nameMatch || topicMatch;
                })
                .count();
        score += Math.min(dsaRepoCount * 20.0, 50.0);

        // DSA-capable languages bonus
        int dsaLangRepos = langDist.entrySet().stream()
                .filter(e -> DSA_LANGS.contains(e.getKey()))
                .mapToInt(Map.Entry::getValue)
                .sum();
        score += Math.min(dsaLangRepos * 3.0, 30.0);

        // Commits in DSA repos
        int dsaCommits = repos.stream()
                .filter(r -> !r.isFork())
                .filter(r -> {
                    String name = r.getRepoName().toLowerCase();
                    return name.contains("dsa") || name.contains("leetcode") || name.contains("algorithm");
                })
                .mapToInt(Repository::getCommits)
                .sum();
        score += Math.min(dsaCommits * 0.2, 20.0);

        return round(Math.min(score, 100));
    }

    private double computeConsistencyScore(User user, List<Repository> repos, int activeRepos, int totalCommits) {
        double score = 0;

        // Active repos in last 6 months (up to 40 pts)
        score += Math.min(activeRepos * 8.0, 40.0);

        // Total commits normalized (up to 30 pts)
        score += Math.min(totalCommits * 0.15, 30.0);

        // Total repos count (up to 15 pts)
        score += Math.min(repos.size() * 1.5, 15.0);

        // Followers signal (up to 10 pts)
        score += Math.min(user.getFollowers() * 0.5, 10.0);

        // Account age bonus (up to 5 pts)
        if (user.getGithubCreatedAt() != null) {
            long months = java.time.temporal.ChronoUnit.MONTHS.between(user.getGithubCreatedAt(), LocalDateTime.now());
            score += Math.min(months * 0.1, 5.0);
        }

        return round(Math.min(score, 100));
    }

    private List<String> generateStrengths(Map<String, Double> scores, User user, List<Repository> repos) {
        List<String> strengths = new ArrayList<>();
        scores.forEach((cat, score) -> {
            if (score >= 70) {
                switch (cat) {
                    case "Frontend" -> strengths.add("Strong in Frontend Development — proficient with modern web technologies.");
                    case "Backend" -> strengths.add("Excellent Backend Engineering skills — solid server-side architecture exposure.");
                    case "DevOps" -> strengths.add("Strong DevOps & Infrastructure knowledge.");
                    case "Database" -> strengths.add("Good Database expertise with solid data management skills.");
                    case "DSA" -> strengths.add("Strong Data Structures & Algorithms foundation.");
                    case "Consistency" -> strengths.add("Highly consistent contributor with regular activity.");
                }
            }
        });
        if (repos.stream().mapToInt(Repository::getStars).sum() > 0 || repos.stream().anyMatch(r -> r.getStars() > 5)) {
            strengths.add("Community recognition — your repos have attracted stars.");
        }
        if (strengths.isEmpty()) {
            strengths.add("Diverse language exposure across multiple domains.");
        }
        return strengths;
    }

    private List<String> generateWeaknesses(Map<String, Double> scores, int activeRepos, int totalCommits) {
        List<String> weaknesses = new ArrayList<>();
        scores.forEach((cat, score) -> {
            if (score < 40) {
                switch (cat) {
                    case "Frontend" -> weaknesses.add("Limited Frontend experience — few frontend repos or technologies.");
                    case "Backend" -> weaknesses.add("Underdeveloped Backend skills — consider building REST APIs or microservices.");
                    case "DevOps" -> weaknesses.add("Low DevOps exposure — minimal containerization or CI/CD experience.");
                    case "Database" -> weaknesses.add("Limited Database hands-on work — explore SQL/NoSQL databases.");
                    case "DSA" -> weaknesses.add("Weak DSA foundation — practice coding challenges regularly.");
                    case "Consistency" -> weaknesses.add("Low contribution consistency — try to maintain a regular commit cadence.");
                }
            }
        });
        if (activeRepos == 0) {
            weaknesses.add("No recently active repositories — stale GitHub profile.");
        }
        if (weaknesses.isEmpty()) {
            weaknesses.add("Consider deepening expertise in lower-scored categories.");
        }
        return weaknesses;
    }

    private List<String> generateRecommendations(Map<String, Double> scores, int activeRepos, int totalCommits, Map<String, Integer> langDist) {
        List<String> recs = new ArrayList<>();

        if (scores.get("DevOps") < 50) {
            recs.add("Learn Docker and containerize your existing projects.");
            recs.add("Set up a CI/CD pipeline with GitHub Actions for at least one project.");
        }
        if (scores.get("DSA") < 50) {
            recs.add("Solve 2–3 LeetCode problems daily to strengthen algorithmic thinking.");
            recs.add("Create a dedicated DSA repository to track your problem-solving progress.");
        }
        if (scores.get("Database") < 50) {
            recs.add("Add MongoDB or PostgreSQL integration to one of your existing projects.");
        }
        if (activeRepos < 3) {
            recs.add("Revive or update at least 2–3 repositories to demonstrate recent activity.");
        }
        if (totalCommits < 50) {
            recs.add("Increase commit frequency — aim for at least 1 commit per day.");
        }
        if (langDist.size() < 3) {
            recs.add("Diversify your language portfolio — try building a project in a new language.");
        }
        if (scores.get("Frontend") < 50 && scores.get("Backend") >= 60) {
            recs.add("Learn React or Vue to become a Full Stack Developer.");
        }
        if (scores.get("Backend") < 50 && scores.get("Frontend") >= 60) {
            recs.add("Build a Node.js or Spring Boot REST API to strengthen your backend skills.");
        }
        if (recs.isEmpty()) {
            recs.add("Continue building diverse projects and contributing to open source.");
            recs.add("Consider writing technical blog posts to showcase your expertise.");
        }
        return recs;
    }

    private List<JobRoleMatch> matchJobRoles(double frontend, double backend, double devops, double database, double dsa) {
        List<JobRoleMatch> matches = new ArrayList<>();

        // Frontend Developer
        double feMatch = calculateRoleMatch(
                new double[]{frontend, backend, devops, database, dsa},
                new double[]{70, 30, 20, 20, 40},
                new double[]{0.40, 0.15, 0.10, 0.10, 0.25}
        );
        matches.add(buildMatch("Frontend Developer", feMatch, frontend, backend, devops, database, dsa, "Frontend"));

        // Backend Developer
        double beMatch = calculateRoleMatch(
                new double[]{frontend, backend, devops, database, dsa},
                new double[]{30, 70, 30, 50, 60},
                new double[]{0.10, 0.35, 0.15, 0.20, 0.20}
        );
        matches.add(buildMatch("Backend Developer", beMatch, frontend, backend, devops, database, dsa, "Backend"));

        // Full Stack Developer
        double fsMatch = calculateRoleMatch(
                new double[]{frontend, backend, devops, database, dsa},
                new double[]{60, 60, 30, 40, 50},
                new double[]{0.25, 0.25, 0.15, 0.20, 0.15}
        );
        matches.add(buildMatch("Full Stack Developer", fsMatch, frontend, backend, devops, database, dsa, "FullStack"));

        // DevOps Engineer
        double doMatch = calculateRoleMatch(
                new double[]{frontend, backend, devops, database, dsa},
                new double[]{20, 40, 80, 40, 40},
                new double[]{0.05, 0.20, 0.45, 0.15, 0.15}
        );
        matches.add(buildMatch("DevOps Engineer", doMatch, frontend, backend, devops, database, dsa, "DevOps"));

        // Data Engineer
        double deMatch = calculateRoleMatch(
                new double[]{frontend, backend, devops, database, dsa},
                new double[]{20, 60, 50, 80, 60},
                new double[]{0.05, 0.20, 0.20, 0.35, 0.20}
        );
        matches.add(buildMatch("Data Engineer", deMatch, frontend, backend, devops, database, dsa, "Data"));

        matches.sort(Comparator.comparingDouble(JobRoleMatch::getMatchPercentage).reversed());
        return matches;
    }

    private double calculateRoleMatch(double[] actual, double[] required, double[] weights) {
        double score = 0;
        for (int i = 0; i < actual.length; i++) {
            double ratio = Math.min(actual[i] / required[i], 1.0);
            score += ratio * weights[i] * 100;
        }
        return round(Math.min(score, 100));
    }

    private JobRoleMatch buildMatch(String role, double matchPct, double fe, double be, double devops, double db, double dsa, String type) {
        List<String> missing = new ArrayList<>();
        if (type.equals("Frontend") && fe < 60) missing.add("Frontend frameworks (React/Vue)");
        if (type.equals("Backend") && be < 60) missing.add("Backend frameworks (Spring/Django/Express)");
        if (type.equals("FullStack")) {
            if (fe < 50) missing.add("Frontend frameworks");
            if (be < 50) missing.add("Backend APIs & server-side logic");
        }
        if ((type.equals("Backend") || type.equals("FullStack") || type.equals("Data")) && db < 40) missing.add("Database (SQL/NoSQL)");
        if (type.equals("DevOps") && devops < 70) missing.add("Docker, Kubernetes, CI/CD pipelines");
        if ((type.equals("Backend") || type.equals("Data")) && dsa < 50) missing.add("DSA & algorithmic problem-solving");

        String fitLevel;
        if (matchPct >= 80) fitLevel = "Excellent";
        else if (matchPct >= 60) fitLevel = "Good";
        else if (matchPct >= 40) fitLevel = "Fair";
        else fitLevel = "Poor";

        return new JobRoleMatch(role, matchPct, missing, fitLevel);
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
