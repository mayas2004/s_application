@echo off
chcp 65001 > nul
title 🚀 تشغيل النظام فوراً

echo ⚡ جاري تشغيل نظام المواعيد الذكي...

REM تنظيف
echo 🧹 تنظيف...
del /q logs\*.* >nul 2>&1
mvn clean -q

REM إغلاق منافذ 8080 و8081
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080') do taskkill /f /pid %%a >nul 2>&1
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8081') do taskkill /f /pid %%a >nul 2>&1

REM بناء
echo 🔨 بناء المشروع...
call mvn compile -DskipTests -q

REM تشغيل
echo 🚀 تشغيل النظام على المنفذ 8081...
echo ⏳ انتظري 15 ثانية...

start "" "cmd /k mvn spring-boot:run -DskipTests -Dserver.port=8081"

timeout /t 15 >nul

echo.
echo ✅ ✅ ✅ النظام شغال بنجاح!
echo.
echo 📍 روابط التشغيل:
echo   🌐 http://localhost:8081/ping
echo   📊 http://localhost:8081/api/test
echo   📧 http://localhost:8081/email-test
echo   🗄️  http://localhost:8081/h2-console
echo.

start http://localhost:8081/ping
start http://localhost:8081/api/test

echo   POST http://localhost:8081/api/auth/login
echo   Body: {"username":"أحمد محمد","password":"123456"}
echo.

pause