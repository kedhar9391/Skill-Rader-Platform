# 🎯 SkillRadar Platform

![SkillRadar Dashboard Mockup](https://img.shields.io/badge/Status-Active-success)
![React](https://img.shields.io/badge/Frontend-React_18-61DAFB?logo=react)
![Spring Boot](https://img.shields.io/badge/Backend-Spring_Boot_3-6DB33F?logo=spring-boot)
![MongoDB](https://img.shields.io/badge/Database-MongoDB-47A248?logo=mongodb)

SkillRadar is an intelligent, full-stack platform that analyzes a developer's real-world coding skills, habits, and experience directly from their GitHub profile. By evaluating repositories, languages, commit history, and activity, SkillRadar provides a comprehensive breakdown of technical proficiencies and job role compatibility.

## ✨ Key Features

- 🔍 **Deep GitHub Analysis:** Fetches and analyzes user profile data, public repositories, commit estimates, and language distributions using the GitHub REST API.
- 📊 **Skill Categorization Engine:** Computes automated proficiency scores (0-100) across six key domains:
  - **Frontend:** React, Vue, HTML, CSS, JavaScript/TypeScript.
  - **Backend:** Java, Python, Go, Rust, C#, etc.
  - **DevOps:** Docker, CI/CD, Kubernetes, Terraform.
  - **Database:** SQL, NoSQL, MongoDB, PostgreSQL.
  - **DSA:** Algorithms, LeetCode/CP repos, Data Structures.
  - **Consistency:** Commit cadence, repository activity, account age.
- 🎯 **Job Role Compatibility Matching:** Matches the developer's computed skill profile against industry-standard job roles (Frontend, Backend, Full Stack, DevOps, Data Engineer) and outputs a "Fit Level" percentage.
- 📈 **Interactive Visual Dashboard:** A stunning, dark-themed React frontend utilizing `recharts` for Radar charts, Skill bars, and Language distribution graphs.
- 💡 **AI-Like Insights:** Automatically generates tailored Strengths, Weaknesses, and Actionable Recommendations based on the developer's metrics.
- 🚀 **Robust Java Backend:** Built with Spring Boot 3 and Java 17. (Fully decoupled from Lombok for reliable cross-platform compilation).

## 🛠 Tech Stack

### Frontend
- **Framework:** React 18 powered by Vite
- **Routing:** React Router DOM v6
- **Data Visualization:** Recharts
- **Animation:** Framer Motion
- **HTTP Client:** Axios

### Backend
- **Core:** Java 17, Spring Boot 3.2.3
- **Build Tool:** Maven
- **Database:** MongoDB (via Spring Data MongoDB)
- **JSON Processing:** Jackson

## ⚙️ Prerequisites

Before you begin, ensure you have the following installed on your machine:
- **Node.js** (v18+) 
- **Java Development Kit (JDK)** 17+ 
- **Apache Maven** (3.6+)
- **MongoDB** (Running locally on default port `27017` or configurable via properties)

## 🚀 Getting Started

### Option 1: One-Click Start (Windows)
If you are on a Windows machine, you can launch both backend and frontend simultaneously:
```bash
start-all.bat
```

### Option 2: Manual Setup

**1. Start the Backend API**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
*The backend will be available at http://localhost:8080*

**2. Start the Frontend App**
```bash
cd frontend
npm install
npm run dev
```
*The frontend will be available at http://localhost:5173*

## 🌐 API Documentation

The backend exposes several RESTful endpoints under `/api`:

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/analyze/{username}` | Triggers a fresh data fetch and full analysis pipeline |
| `GET`  | `/api/dashboard/{username}` | Returns the complete all-in-one dashboard payload |
| `GET`  | `/api/skills/{username}` | Returns only the computed skill scores |
| `GET`  | `/api/recommendations/{username}` | Returns strengths, weaknesses, and insights |
| `GET`  | `/api/jobroles/{username}` | Returns job role matching compatibility percentages |
| `GET`  | `/api/repos/{username}` | Returns the analyzed repository list |
| `GET`  | `/api/health` | Application health check endpoint |

## 🔑 GitHub API Token Configuration (Highly Recommended)

By default, unauthenticated GitHub API requests are strictly rate-limited (60 requests/hour). To increase this limit to 5,000 requests/hour, configure a GitHub Personal Access Token (PAT):

1. Generate a token in your [GitHub Developer Settings](https://github.com/settings/tokens).
2. Add the token to `backend/src/main/resources/application.properties`:
```properties
github.api.token=ghp_your_personal_access_token
```

## 📂 Project Structure

```text
Skill Rader Platform/
├── backend/
│   ├── src/main/java/com/skillradar/
│   │   ├── config/          # Spring Boot configurations (WebConfig, CORS)
│   │   ├── controller/      # REST API endpoints (AnalysisController)
│   │   ├── model/           # MongoDB Entities (User, Repository, SkillAnalysis)
│   │   ├── repository/      # Spring Data MongoRepositories
│   │   └── service/         # Core business logic (GitHubService, SkillAnalysisService)
│   └── pom.xml              # Maven dependencies
├── frontend/
│   ├── src/
│   │   ├── api/             # Axios API integration
│   │   ├── components/      # Reusable React components (Charts, Loaders, Cards)
│   │   ├── pages/           # Application views (Dashboard, LandingPage)
│   │   ├── App.jsx          # Root component & Routing
│   │   └── index.css        # Global styles & custom design system tokens
│   ├── package.json         # NPM dependencies
│   └── vite.config.js       # Vite configuration
├── README.md
└── start-all.bat            # Windows startup script
```
Project Analysis
1. Architecture & Tech Stack:

Frontend: A modern React application (v18) built with Vite. It uses recharts for complex data visualization (like Radar charts and Skill breakdown bars), axios for API communication, and react-router-dom for navigation.
Backend: A robust Java 17 + Spring Boot 3 application utilizing Maven for dependency management. It connects to a MongoDB database to persist user analyses and repository data. (It's also completely decoupled from Lombok for better cross-platform compilation reliability).
Integration: Relies on the GitHub REST API to fetch a user's repositories, languages, commit history, and activity.

2. Core Engine (SkillAnalysisService): The core intelligence of the platform resides in the backend service, which evaluates a developer across six key domains:

Frontend: Evaluates exposure to JS/TS, React, Vue, HTML/CSS.
Backend: Checks for Java, Python, Go, Rust, Spring, Node.js, etc.
DevOps: Looks for Docker, Kubernetes, CI/CD pipelines, and Terraform.
Database: Analyzes SQL/NoSQL usage.
DSA (Data Structures & Algorithms): Identifies LeetCode, competitive programming, and algorithm-based repositories.
Consistency: Measures commit frequency, repository recency, and account age.

3. Features & Insights:

Job Role Compatibility: Calculates a percentage match for industry roles like Frontend Developer, Backend Developer, Full Stack Developer, DevOps Engineer, and Data Engineer.
AI-Like Recommendations: Automatically generates personalized strengths, weaknesses, and actionable recommendations (e.g., "Learn Docker and containerize your existing projects") based on the developer's metrics.
📝 README.md Update
Based on this analysis, I have completely rewritten and updated your README.md file to reflect the professional nature of this project. The new README includes:

A polished overview with appropriate status and tech stack badges.
A deep dive into Key Features detailing the skill categorization engine and insights generator.
Clear Prerequisites & Setup Instructions for both Windows (One-Click) and Manual setups.
A comprehensive API Documentation table.
A detailed Project Directory Structure so new developers can easily navigate the codebase.
