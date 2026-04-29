@echo off
echo ============================================
echo   Developer Skill Radar Platform
echo ============================================
echo.
echo Starting Frontend (React + Vite)...
start "Frontend" cmd /k "cd /d %~dp0frontend && npm run dev"
echo.
echo Starting Backend (Spring Boot)...
if exist "%~dp0backend\apache-maven-3.9.6\bin\mvn.cmd" (
    start "Backend" cmd /k "cd /d %~dp0backend && .\apache-maven-3.9.6\bin\mvn.cmd spring-boot:run"
) else (
    start "Backend" cmd /k "cd /d %~dp0backend && mvn spring-boot:run"
)
echo.
echo ============================================
echo   Frontend: http://localhost:5173
echo   Backend:  http://localhost:8080
echo   Health:   http://localhost:8080/api/health
echo ============================================
echo.
echo Make sure MongoDB is running on port 27017
pause
