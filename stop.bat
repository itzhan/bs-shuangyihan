@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM ============================================
REM 环保志愿活动管理系统 - 停止脚本 (Windows)
REM ============================================

REM 配置
set "BACKEND_PORT=8100"
set "ADMIN_PORT=9527"
set "FRONTEND_PORT=5173"

echo.
echo ============================================
echo   环保志愿活动管理系统 - 停止服务
echo ============================================
echo.

REM 停止函数
:stop_by_port
setlocal
set "port=%~1"
set "name=%~2"
set "found=false"

REM 查找占用端口的进程
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%port% " ^| findstr "LISTENING"') do (
    set "pid=%%a"
    set "found=true"
    echo [停止] %name% (端口: %port%, PID: !pid!)...
    taskkill /F /PID !pid! >nul 2>&1
    if not errorlevel 1 (
        echo ✓ %name% 已停止
    )
)
if "!found!"=="false" (
    echo ✓ %name% 未运行
)
endlocal
goto :eof

REM 停止后端
call :stop_by_port %BACKEND_PORT% "后端服务"

REM 停止管理端
call :stop_by_port %ADMIN_PORT% "管理端服务"

REM 停止用户端
call :stop_by_port %FRONTEND_PORT% "用户端服务"

REM 清理 Java 进程（Spring Boot）
echo [清理] 清理 Spring Boot 进程...
for /f "tokens=2" %%a in ('tasklist /FI "IMAGENAME eq java.exe" /FO CSV ^| findstr /C:"java.exe"') do (
    set "pid=%%a"
    set "pid=!pid:"=!"
    REM 检查是否是 Spring Boot 进程
    wmic process where "ProcessId=!pid!" get CommandLine 2>nul | findstr /i "spring-boot" >nul
    if not errorlevel 1 (
        echo   停止进程 PID: !pid!
        taskkill /F /PID !pid! >nul 2>&1
    )
)

REM 清理 Maven 进程
echo [清理] 清理 Maven 进程...
tasklist /FI "IMAGENAME eq java.exe" /FO CSV | findstr /C:"java.exe" >nul
if not errorlevel 1 (
    for /f "tokens=2" %%a in ('tasklist /FI "IMAGENAME eq java.exe" /FO CSV ^| findstr /C:"java.exe"') do (
        set "pid=%%a"
        set "pid=!pid:"=!"
        wmic process where "ProcessId=!pid!" get CommandLine 2>nul | findstr /i "maven" >nul
        if not errorlevel 1 (
            echo   停止进程 PID: !pid!
            taskkill /F /PID !pid! >nul 2>&1
        )
    )
)

REM 清理 Node.js 进程（pnpm dev）
echo [清理] 清理 Node.js 进程...
for /f "tokens=2" %%a in ('tasklist /FI "IMAGENAME eq node.exe" /FO CSV ^| findstr /C:"node.exe"') do (
    set "pid=%%a"
    set "pid=!pid:"=!"
    wmic process where "ProcessId=!pid!" get CommandLine 2>nul | findstr /i "vite\|pnpm\|dev" >nul
    if not errorlevel 1 (
        echo   停止进程 PID: !pid!
        taskkill /F /PID !pid! >nul 2>&1
    )
)

REM 关闭相关窗口
echo [清理] 关闭相关窗口...
taskkill /FI "WINDOWTITLE eq 环保志愿活动管理系统*" /F >nul 2>&1

echo.
echo ✓ 所有服务已停止
echo.
pause
