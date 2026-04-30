@echo off
chcp 65001 >nul
title 爱婴坊收银系统 - 构建打包

echo ========================================
echo    爱婴坊收银系统构建脚本
echo ========================================
echo.

set PROJECT_DIR=%~dp0
cd /d "%PROJECT_DIR%"

echo [步骤 1/4] 清理旧构建...
echo.
if exist target (
    echo [信息] 清理 target 目录...
    rmdir /s /q target 2>nul
)
if exist output (
    echo [信息] 清理 output 目录...
    rmdir /s /q output 2>nul
)
if exist build (
    echo [信息] 清理 build 目录...
    rmdir /s /q build 2>nul
)

echo.
echo [步骤 2/4] 构建Maven项目...
echo.
echo [信息] 正在执行 mvn clean package...
echo.

call mvn clean package -DskipTests

if %errorlevel% neq 0 (
    echo.
    echo [错误] Maven构建失败!
    echo.
    pause
    exit /b 1
)

echo.
echo [步骤 3/4] 准备打包文件...
echo.

if not exist "config" mkdir "config"
if not exist "sql" mkdir "sql"

if exist "src\main\resources\application.yml" (
    copy "src\main\resources\application.yml" "config\" /Y >nul
)
if exist "src\main\resources\sql\database_schema.sql" (
    copy "src\main\resources\sql\database_schema.sql" "sql\" /Y >nul
)
if exist "src\main\resources\sql\test_data.sql" (
    copy "src\main\resources\sql\test_data.sql" "sql\" /Y >nul
)

echo [成功] 打包文件准备完成

echo.
echo [步骤 4/4] 生成构建目录...
echo.

if not exist "build" mkdir "build"
if exist "target\babyshop-cashier.exe" (
    copy "target\babyshop-cashier.exe" "build\" /Y >nul
    echo [成功] 复制exe到build目录
)
if exist "target\babyshop-cashier.jar" (
    copy "target\babyshop-cashier.jar" "build\" /Y >nul
    echo [成功] 复制jar到build目录
)

echo.
echo ========================================
echo    构建完成!
echo ========================================
echo.
echo 构建产物:
echo   - JAR包: target\babyshop-cashier.jar
echo   - EXE:   target\babyshop-cashier.exe
echo   - 打包目录: build\
echo.
echo 下一步操作:
echo   1. 安装 Inno Setup 编译器
echo   2. 使用 Inno Setup 打开 installer\setup.iss
echo   3. 编译生成安装包
echo   4. 或者直接运行 build\babyshop-cashier.exe 测试
echo.
echo 注意:
echo   - 生成的exe需要jre目录才能独立运行
echo   - 完整安装需要使用Inno Setup打包
echo.
echo ========================================
echo.
pause
