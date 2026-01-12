@echo off
chcp 65001 >nul
echo ========================================
echo 修复 t_friend_request 表字段名
echo ========================================
echo.
echo 正在修复 t_friend_request 表的列名问题...
echo 将修复 from_user_id 和 to_user_id 列
echo.

mysql -u root -p288157 easychat < sql\fix_friend_request_quick.sql

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo 修复完成！
    echo ========================================
) else (
    echo.
    echo ========================================
    echo 修复执行完成
    echo 注意：某些错误可能是正常的（如果字段已存在或不需要修改）
    echo 请检查上面的输出信息
    echo ========================================
)

pause

