@echo off
chcp 65001 >nul
echo ========================================
echo 创建 SuperAdmin 管理员账号
echo ========================================
echo.
echo 账号：SuperAdmin
echo 密码：123456
echo.
echo 正在执行 SQL 脚本...
echo.

mysql -u root -p easychat < sql\create_superadmin.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo SuperAdmin 账号创建完成！
    echo ========================================
    echo.
    echo 账号：SuperAdmin
    echo 密码：123456
    echo.
    echo 注意：如果 BCrypt 哈希不工作，请运行 generate_password_hash.bat 生成新的哈希
    echo 然后更新 sql\create_superadmin.sql 中的 password_hash 值
    echo ========================================
) else (
    echo.
    echo ========================================
    echo 执行失败，请检查错误信息
    echo ========================================
)

pause

