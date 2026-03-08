@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM ============================================
REM 环保志愿活动管理系统 - 启动脚本 (Windows)
REM 仅启动服务，不进行依赖安装和数据库初始化
REM ============================================

REM 项目路径
set "PROJECT_DIR=%~dp0"
set "BACKEND_DIR=%PROJECT_DIR%backend"
set "ADMIN_DIR=%PROJECT_DIR%admin"
set "FRONTEND_DIR=%PROJECT_DIR%frontend"

REM 配置
set "BACKEND_PORT=8100"
set "ADMIN_PORT=9527"
set "FRONTEND_PORT=5173"

REM Banner
echo.
echo ══════════════════════════════════════════════
echo.
echo       🌿 环保志愿活动管理系统 🌿
echo       Environmental Volunteer Activity
echo       Management System
echo.
echo ══════════════════════════════════════════════
echo.

REM ============================================
REM 第一步：检查端口占用并清理
REM ============================================
echo [第一步] 端口检查
echo.

call :kill_port %BACKEND_PORT% "后端"
call :kill_port %ADMIN_PORT% "管理端"
call :kill_port %FRONTEND_PORT% "用户端"
echo.
goto :after_kill_port

:kill_port
setlocal
set "port=%~1"
set "name=%~2"
set "found=false"
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%port% " ^| findstr "LISTENING"') do (
    set "pid=%%a"
    set "found=true"
    echo   ⚠ 端口 %port% ^(%name%^) 被占用，正在强制释放 (PID: !pid!)...
    taskkill /F /PID !pid! >nul 2>&1
)
if "!found!"=="false" (
    echo   ✓ 端口 %port% ^(%name%^) 可用
)
endlocal
goto :eof

:after_kill_port

REM ============================================
REM 第二步：启动所有服务
REM ============================================
echo [第二步] 启动服务
echo.

REM 启动后端（新窗口）
echo [启动] 后端服务 (Spring Boot)...
start "🌿 环保志愿系统 - 后端服务 (8100)" cmd /k "cd /d %BACKEND_DIR% && color 0A && echo ══════════════════════════════════════ && echo   后端服务 - Spring Boot && echo   端口: 8100 && echo ══════════════════════════════════════ && echo. && mvn spring-boot:run 2>&1"

timeout /t 3 /nobreak >nul

REM 启动管理端（新窗口）
echo [启动] 管理端前端...
start "🌿 环保志愿系统 - 管理端 (9527)" cmd /k "cd /d %ADMIN_DIR% && color 0B && echo ══════════════════════════════════════ && echo   管理端前端 - Admin && echo   端口: 9527 && echo ══════════════════════════════════════ && echo. && pnpm dev 2>&1"

timeout /t 2 /nobreak >nul

REM 启动用户端（新窗口）
echo [启动] 用户端前端...
start "🌿 环保志愿系统 - 用户端 (5173)" cmd /k "cd /d %FRONTEND_DIR% && color 0E && echo ══════════════════════════════════════ && echo   用户端前端 - Frontend && echo   端口: 5173 && echo ══════════════════════════════════════ && echo. && pnpm dev 2>&1"

REM 等待服务启动
echo.
echo 等待服务启动...
timeout /t 8 /nobreak >nul

REM ============================================
REM 显示访问信息
REM ============================================
echo.
echo ════════════════════════════════════════════════════
echo.
echo              🌐 服务访问信息
echo.
echo ════════════════════════════════════════════════════
echo.
echo   后端 API:   http://localhost:%BACKEND_PORT%
echo   管理端:     http://localhost:%ADMIN_PORT%
echo   用户端:     http://localhost:%FRONTEND_PORT%
echo.
echo ════════════════════════════════════════════════════
echo.
echo              👤 测试账号信息
echo.
echo ════════════════════════════════════════════════════
echo.
echo   角色        用户名         密码
echo   ──────────────────────────────────────────────
echo   管理员      admin          123456
echo   管理员      manager        123456
echo   志愿者      zhangsan       123456   (张三)
echo   志愿者      lisi           123456   (李四)
echo   志愿者      wangwu         123456   (王五)
echo   志愿者      zhaoliu        123456   (赵六)
echo.
echo ════════════════════════════════════════════════════
echo.
echo   提示: 各服务在独立窗口中运行
echo   关闭对应窗口即可停止对应服务
echo   如遇报错，请查看对应服务窗口的输出
echo.
echo ════════════════════════════════════════════════════
echo.
pause
