@echo off
title DTM Frontend Dev Server
cd /d "%~dp0frontend"
echo Starting DTM Frontend Dev Server...
echo.
npm run dev
pause
cd frontend

npm run dev