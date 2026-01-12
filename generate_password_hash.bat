@echo off
chcp 65001 >nul
echo ========================================
echo 生成 SuperAdmin 密码哈希
echo ========================================
echo.

cd /d %~dp0
mvn compile exec:java -Dexec.mainClass="com.guo.easychat.util.GeneratePasswordHash" -Dexec.classpathScope=compile

pause

