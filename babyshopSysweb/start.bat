@echo off
chcp 65001
title 母婴店收银台系统

echo ========================================
echo      母婴店收银台系统启动脚本
echo ========================================
echo.

set JAVA_HOME=
set JAVA_EXE=java

where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Java运行环境，请先安装JDK 8或更高版本
    echo 下载地址: https://adoptium.net/temurin/releases/?version=8
    pause
    exit /b 1
)

echo [信息] Java环境检查通过
java -version
echo.

cd /d "%~dp0"

if exist "config\application.yml" (
    echo [信息] 使用外部配置文件: config\application.yml
    set SPRING_CONFIG_LOCATION=file:./config/application.yml
) else (
    echo [信息] 使用内置配置
)

echo [信息] 正在启动系统...
echo [信息] 服务启动后请访问: http://localhost:8080
echo.
echo ========================================
echo   默认账号: admin / 123456 (管理员)
echo   默认账号: cashier / 123456 (收银员)
echo ========================================
echo.

start "" "http://localhost:8080"

java -jar babyshop-cashier.jar

if %errorlevel% neq 0 (
    echo.
    echo [错误] 系统启动失败，请检查错误信息
    pause
)
