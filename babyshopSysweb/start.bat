@echo off
chcp 65001 >nul
title 爱婴坊收银系统

echo ========================================
echo    爱婴坊收银系统启动中...
echo ========================================
echo.

set JAVA_HOME=
set JAVA_EXE=java

if exist "%~dp0jre\bin\java.exe" (
    set JAVA_EXE="%~dp0jre\bin\java.exe"
    echo [信息] 使用内置JRE环境
) else (
    echo [信息] 使用系统JRE环境
)

echo.
echo [信息] 检查配置文件...
if exist "%~dp0config\application.yml" (
    set CONFIG_FILE="%~dp0config\application.yml"
    echo [信息] 使用外部配置文件: %CONFIG_FILE%
) else (
    echo [警告] 未找到外部配置文件，使用默认配置
)

echo.
echo [信息] 正在启动服务...
echo [信息] 服务启动后请访问: http://localhost:8080
echo [信息] 收银台地址: http://localhost:8080/cashier
echo.
echo [提示] 请勿关闭此窗口，关闭窗口将停止服务
echo [提示] 按 Ctrl+C 可以停止服务
echo.
echo ========================================

cd /d "%~dp0"

if exist "%~dp0babyshop-cashier.jar" (
    "%JAVA_EXE%" -jar -Dfile.encoding=UTF-8 "%~dp0babyshop-cashier.jar"
) else (
    echo [错误] 未找到程序文件: babyshop-cashier.jar
    echo.
    pause
    exit /b 1
)

pause
