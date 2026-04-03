@echo off
title DTM Backend Server
cd /d "%~dp0backend"
echo Starting DTM Backend Server...
echo.
mvn spring-boot:run
pause
