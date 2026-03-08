#!/bin/bash

# ============================================
# 环保志愿活动管理系统 - 停止脚本 (Mac/Linux)
# ============================================

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# 项目路径
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOGS_DIR="$PROJECT_DIR/.logs"

# 配置
BACKEND_PORT="8100"
ADMIN_PORT="9527"
FRONTEND_PORT="5173"

# PID 文件
BACKEND_PID="$LOGS_DIR/backend.pid"
ADMIN_PID="$LOGS_DIR/admin.pid"
FRONTEND_PID="$LOGS_DIR/frontend.pid"

echo -e "${CYAN}"
echo "============================================"
echo "  环保志愿活动管理系统 - 停止服务"
echo "============================================"
echo -e "${NC}"

# 停止函数
stop_service() {
    local pid_file=$1
    local port=$2
    local name=$3
    
    # 通过 PID 文件停止
    if [ -f "$pid_file" ]; then
        local pid=$(cat "$pid_file")
        if ps -p "$pid" > /dev/null 2>&1; then
            echo -e "${BLUE}[停止]${NC} $name (PID: $pid)..."
            kill "$pid" 2>/dev/null || true
            sleep 1
            # 如果还在运行，强制杀死
            if ps -p "$pid" > /dev/null 2>&1; then
                kill -9 "$pid" 2>/dev/null || true
            fi
            echo -e "${GREEN}✓${NC} $name 已停止"
        fi
        rm -f "$pid_file"
    fi
    
    # 通过端口停止（备用方法）
    local port_pids=$(lsof -ti:$port 2>/dev/null || true)
    if [ -n "$port_pids" ]; then
        echo -e "${BLUE}[停止]${NC} $name (端口: $port)..."
        echo "$port_pids" | xargs kill -9 2>/dev/null || true
        echo -e "${GREEN}✓${NC} $name 端口进程已清理"
    fi
}

# 停止后端
stop_service "$BACKEND_PID" "$BACKEND_PORT" "后端服务"

# 停止管理端
stop_service "$ADMIN_PID" "$ADMIN_PORT" "管理端服务"

# 停止用户端
stop_service "$FRONTEND_PID" "$FRONTEND_PORT" "用户端服务"

# 清理 tail 进程（查找所有 tail 进程，特别是 tail -f 日志的）
TAIL_PIDS=$(ps aux | grep -E "tail.*\.logs" | grep -v grep | awk '{print $2}' || true)
if [ -n "$TAIL_PIDS" ]; then
    echo -e "${BLUE}[清理]${NC} 清理日志监控进程..."
    echo "$TAIL_PIDS" | xargs kill -9 2>/dev/null || true
    echo -e "${GREEN}✓${NC} 日志监控进程已清理"
fi

# 清理 Maven 进程（Spring Boot 可能启动的）
MAVEN_PIDS=$(ps aux | grep -E "mvn.*spring-boot" | grep -v grep | awk '{print $2}' || true)
if [ -n "$MAVEN_PIDS" ]; then
    echo -e "${BLUE}[清理]${NC} 清理 Maven 进程..."
    echo "$MAVEN_PIDS" | xargs kill -9 2>/dev/null || true
    echo -e "${GREEN}✓${NC} Maven 进程已清理"
fi

# 清理 pnpm 进程
PNPM_PIDS=$(ps aux | grep -E "pnpm.*dev" | grep -v grep | awk '{print $2}' || true)
if [ -n "$PNPM_PIDS" ]; then
    echo -e "${BLUE}[清理]${NC} 清理 pnpm 进程..."
    echo "$PNPM_PIDS" | xargs kill -9 2>/dev/null || true
    echo -e "${GREEN}✓${NC} pnpm 进程已清理"
fi

echo ""
echo -e "${GREEN}所有服务已停止${NC}"
