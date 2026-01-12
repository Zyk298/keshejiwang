@echo off
chcp 65001 >nul
echo ========================================
echo EasyChat 数据库初始化脚本
echo ========================================
echo.
echo 正在初始化数据库...
echo.

mysql -u root -p288157 < sql\init_database.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo 数据库初始化成功！
    echo ========================================
) else (
    echo.
    echo ========================================
    echo 数据库初始化失败，请检查：
    echo 1. MySQL 服务是否已启动
    echo 2. 用户名和密码是否正确
    echo 3. MySQL 是否在 PATH 环境变量中
    echo ========================================
    pause
)

