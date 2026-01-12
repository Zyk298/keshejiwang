@echo off
chcp 65001 >nul
echo ========================================
echo 修复 SuperAdmin 密码
echo ========================================
echo.
echo 步骤1：生成正确的 BCrypt 哈希值
echo.

cd /d %~dp0
mvn compile exec:java -Dexec.mainClass="com.guo.easychat.util.TestPasswordHash" -Dexec.classpathScope=compile

echo.
echo ========================================
echo 步骤2：如果上面的测试显示哈希值不匹配
echo 请将生成的新哈希值复制到 sql\fix_superadmin_password.sql 中
echo 然后运行以下命令更新数据库：
echo.
echo mysql -u root -p easychat ^< sql\fix_superadmin_password.sql
echo ========================================
echo.

pause

