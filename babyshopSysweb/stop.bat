@echo off
chcp 65001 >nul
title 停止爱婴坊收银系统

echo ========================================
echo    正在停止爱婴坊收银系统...
echo ========================================
echo.

echo [信息] 查找并停止Java进程...

for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8080"') do (
    echo [信息] 找到进程PID: %%a
    taskkill /F /PID %%a >nul 2>&1
    if %errorlevel% equ 0 (
        echo [成功] 进程已停止
    ) else (
        echo [警告] 进程停止失败，可能需要手动停止
    )
)

echo.
echo [信息] 检查是否还有相关进程...
tasklist | findstr "java.exe" | findstr "babyshop" >nul 2>&1
if %errorlevel% equ 0 (
    echo [警告] 仍有相关Java进程运行中
    taskkill /F /IM java.exe 2>&1
) else (
    echo [成功] 所有相关进程已停止
)

echo.
echo ========================================
echo    服务已停止
echo ========================================
echo.
pause
