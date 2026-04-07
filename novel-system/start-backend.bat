@echo off
set DB_USERNAME=root
set DB_PASSWORD=123456
set JWT_SECRET=ty2rwkstFPMB+rvrmuEaefpUS2f8B6gsOLGUEoA/znJmCu6/eHqLhM0XEN0rTrSMHrwPDx1uR6xfHGQ2kebMBA==
set DRUID_USERNAME=admin
set DRUID_PASSWORD=admin123
cd /d d:\code\novel-system\backend
C:\Work\apache-maven-3.9.14-bin\apache-maven-3.9.14\bin\mvn spring-boot:run -DskipTests
pause
