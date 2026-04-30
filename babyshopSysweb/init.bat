@echo off
chcp 65001 >nul
title 爱婴坊收银系统初始化

echo ========================================
echo    爱婴坊收银系统初始化向导
echo ========================================
echo.

echo [步骤 1/3] 检查系统环境...
echo.

set MYSQL_PATH=
set MYSQL_EXE=mysql

where mysql >nul 2>&1
if %errorlevel% equ 0 (
    set MYSQL_EXE=mysql
    echo [成功] 找到MySQL命令行工具
) else (
    echo [警告] 未找到MySQL命令行工具
    echo.
    echo 请确保:
    echo   1. MySQL已安装并启动
    echo   2. MySQL bin目录已添加到系统PATH
    echo   3. 或者手动运行 sql/database_schema.sql 文件
    echo.
    goto manual_config
)

echo.
echo [步骤 2/3] 数据库配置...
echo.

echo 请输入MySQL数据库连接信息:
echo.

set /p MYSQL_HOST="MySQL主机地址 (默认: localhost): "
if "%MYSQL_HOST%"=="" set MYSQL_HOST=localhost

set /p MYSQL_PORT="MySQL端口 (默认: 3306): "
if "%MYSQL_PORT%"=="" set MYSQL_PORT=3306

set /p MYSQL_USER="MySQL用户名 (默认: root): "
if "%MYSQL_USER%"=="" set MYSQL_USER=root

set /p MYSQL_PASS="MySQL密码: "

echo.
echo [信息] 正在连接数据库...
echo.

"%MYSQL_EXE%" -h%MYSQL_HOST% -P%MYSQL_PORT% -u%MYSQL_USER% -p%MYSQL_PASS% -e "SELECT 1;" >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 数据库连接失败!
    echo.
    echo 请检查:
    echo   1. MySQL服务是否已启动
    echo   2. 用户名密码是否正确
    echo   3. 端口是否正确
    echo.
    goto manual_config
)

echo [成功] 数据库连接成功!
echo.
echo [信息] 正在初始化数据库...

if exist "%~dp0sql\database_schema.sql" (
    echo [信息] 执行数据库表结构...
    "%MYSQL_EXE%" -h%MYSQL_HOST% -P%MYSQL_PORT% -u%MYSQL_USER% -p%MYSQL_PASS% < "%~dp0sql\database_schema.sql" >nul 2>&1
    if %errorlevel% equ 0 (
        echo [成功] 数据库表结构初始化完成
    ) else (
        echo [警告] 表结构初始化可能有问题，请手动检查
    )
)

if exist "%~dp0sql\test_data.sql" (
    echo [信息] 导入测试数据...
    "%MYSQL_EXE%" -h%MYSQL_HOST% -P%MYSQL_PORT% -u%MYSQL_USER% -p%MYSQL_PASS% -D babyshop_cashier < "%~dp0sql\test_data.sql" >nul 2>&1
    if %errorlevel% equ 0 (
        echo [成功] 测试数据导入完成
    ) else (
        echo [警告] 测试数据导入可能有问题
    )
)

echo.
echo [步骤 3/3] 生成配置文件...
echo.

if not exist "%~dp0config" mkdir "%~dp0config"

(
echo server:
echo   port: 8080
echo.
echo spring:
echo   datasource:
echo     driver-class-name: com.mysql.cj.jdbc.Driver
echo     url: jdbc:mysql://%MYSQL_HOST%:%MYSQL_PORT%/babyshop_cashier?useUnicode=true^&characterEncoding=utf8^&useSSL=false^&serverTimezone=Asia/Shanghai^&allowPublicKeyRetrieval=true
echo     username: %MYSQL_USER%
echo     password: %MYSQL_PASS%
echo.
echo mybatis-plus:
echo   configuration:
echo     log-impl: org.apache.ibatis.logging.nologging.NoLoggingImpl
) > "%~dp0config\application.yml"

echo [成功] 配置文件已生成: %~dp0config\application.yml
echo.
goto complete

:manual_config
echo.
echo ========================================
echo    手动配置说明
echo ========================================
echo.
echo 如果自动配置失败，请按以下步骤手动配置:
echo.
echo 1. 数据库初始化:
echo    - 打开MySQL客户端或使用MySQL Workbench
echo    - 执行 sql/database_schema.sql 文件
echo    - 执行 sql/test_data.sql 文件 (可选，导入测试数据)
echo.
echo 2. 修改数据库连接配置:
echo    - 编辑 config/application.yml 文件
echo    - 修改以下数据库连接信息:
echo      url: jdbc:mysql://localhost:3306/babyshop_cashier?...
echo      username: your_username
echo      password: your_password
echo.
echo 3. 启动服务:
echo    - 双击 start.bat 启动服务
echo    - 访问 http://localhost:8080
echo.
echo 数据库信息:
echo   数据库名: babyshop_cashier
echo   默认测试会员手机号: 13800138001
echo.

:complete
echo.
echo ========================================
echo    初始化完成!
echo ========================================
echo.
echo 访问地址:
echo   系统首页: http://localhost:8080
echo   收银台:   http://localhost:8080/cashier
echo.
echo 测试会员 (可选):
echo   手机号: 13800138001
echo   储值余额: 500.00元
echo   可用积分: 1200分
echo.
echo ========================================
echo.
set /p START_NOW="是否现在启动服务? (Y/N): "
if /i "%START_NOW%"=="Y" (
    start "" "%~dp0start.bat"
)
echo.
pause
