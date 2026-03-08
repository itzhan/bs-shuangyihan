#!/bin/bash

# ============================================
# 环保志愿活动管理系统 - 启动脚本 (Mac/Linux)
# 自动安装依赖 | 自动初始化数据库 | 自动清理端口
# ============================================

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
MAGENTA='\033[0;35m'
BOLD='\033[1m'
NC='\033[0m'

# 项目路径
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$PROJECT_DIR/backend"
ADMIN_DIR="$PROJECT_DIR/admin"
FRONTEND_DIR="$PROJECT_DIR/frontend"
SQL_DIR="$PROJECT_DIR/sql"
LOGS_DIR="$PROJECT_DIR/.logs"

# 配置
DB_HOST="localhost"
DB_PORT="3306"
DB_NAME="eco_volunteer"
DB_USER="root"
DB_PASS="ab123168"
BACKEND_PORT="8100"
ADMIN_PORT="9527"
FRONTEND_PORT="5173"

# PID 文件
BACKEND_PID_FILE="$LOGS_DIR/backend.pid"
ADMIN_PID_FILE="$LOGS_DIR/admin.pid"
FRONTEND_PID_FILE="$LOGS_DIR/frontend.pid"

# 创建日志目录
mkdir -p "$LOGS_DIR"

# ============================================
# Banner
# ============================================
echo -e "${CYAN}${BOLD}"
echo "╔══════════════════════════════════════════════╗"
echo "║                                              ║"
echo "║      🌿 环保志愿活动管理系统 🌿              ║"
echo "║      Environmental Volunteer Activity         ║"
echo "║      Management System                        ║"
echo "║                                              ║"
echo "╚══════════════════════════════════════════════╝"
echo -e "${NC}"

# ============================================
# 清理函数（Ctrl+C 时调用）
# ============================================
cleanup() {
    echo ""
    echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${YELLOW}  正在停止所有服务...${NC}"
    echo -e "${YELLOW}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"

    # 停止 tail 日志进程
    kill "$TAIL_BACKEND_PID" "$TAIL_ADMIN_PID" "$TAIL_FRONTEND_PID" 2>/dev/null || true

    # 停止通过 PID 文件记录的进程
    for pid_file in "$BACKEND_PID_FILE" "$ADMIN_PID_FILE" "$FRONTEND_PID_FILE"; do
        if [ -f "$pid_file" ]; then
            local pid=$(cat "$pid_file")
            kill "$pid" 2>/dev/null || true
            kill -9 "$pid" 2>/dev/null || true
            rm -f "$pid_file"
        fi
    done

    # 通过端口清理残留进程
    for port in $BACKEND_PORT $ADMIN_PORT $FRONTEND_PORT; do
        lsof -ti:"$port" 2>/dev/null | xargs kill -9 2>/dev/null || true
    done

    echo -e "${GREEN}✓ 所有服务已停止${NC}"
    exit 0
}

trap cleanup SIGINT SIGTERM

# ============================================
# 工具函数
# ============================================
check_command() {
    command -v "$1" &>/dev/null
}

print_step() {
    echo -e "${BLUE}[检查]${NC} $1"
}

print_ok() {
    echo -e "${GREEN}  ✓${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}  ⚠${NC} $1"
}

print_fail() {
    echo -e "${RED}  ✗${NC} $1"
}

print_install() {
    echo -e "${MAGENTA}  ⬇${NC} 正在安装 $1 ..."
}

# ============================================
# 第一步：检查并安装 Homebrew
# ============================================
echo -e "${CYAN}${BOLD}【第一步】检查系统依赖${NC}"
echo ""

print_step "检查 Homebrew 包管理器..."
if ! check_command brew; then
    print_warn "Homebrew 未安装，正在自动安装..."
    /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
    # 加载 brew 环境
    if [ -f /opt/homebrew/bin/brew ]; then
        eval "$(/opt/homebrew/bin/brew shellenv)"
    elif [ -f /usr/local/bin/brew ]; then
        eval "$(/usr/local/bin/brew shellenv)"
    fi
    if ! check_command brew; then
        print_fail "Homebrew 安装失败，请手动安装: https://brew.sh"
        exit 1
    fi
fi
print_ok "Homebrew 已就绪"

# ============================================
# 第二步：检查并安装 Java 17
# ============================================
print_step "检查 Java 17..."
JAVA_OK=false
if check_command java; then
    JAVA_VER=$(java -version 2>&1 | head -n 1 | sed 's/.*"\(.*\)".*/\1/' | cut -d. -f1)
    if [ "$JAVA_VER" = "17" ]; then
        JAVA_OK=true
        print_ok "Java 17 已安装: $(java -version 2>&1 | head -n 1)"
    else
        print_warn "当前 Java 版本为 $JAVA_VER，需要 Java 17"
    fi
fi
if [ "$JAVA_OK" = false ]; then
    print_install "OpenJDK 17"
    brew install openjdk@17
    # 创建符号链接
    sudo ln -sfn "$(brew --prefix openjdk@17)/libexec/openjdk.jdk" /Library/Java/JavaVirtualMachines/openjdk-17.jdk 2>/dev/null || true
    export JAVA_HOME="$(brew --prefix openjdk@17)/libexec/openjdk.jdk/Contents/Home"
    export PATH="$JAVA_HOME/bin:$PATH"
    if check_command java; then
        print_ok "Java 17 安装成功: $(java -version 2>&1 | head -n 1)"
    else
        print_fail "Java 17 安装失败"
        exit 1
    fi
fi

# ============================================
# 第三步：检查并安装 Maven
# ============================================
print_step "检查 Maven..."
if ! check_command mvn; then
    print_install "Maven"
    brew install maven
    if ! check_command mvn; then
        print_fail "Maven 安装失败"
        exit 1
    fi
fi
print_ok "Maven 已就绪: $(mvn -version 2>&1 | head -n 1)"

# ============================================
# 第四步：检查并安装 Node.js
# ============================================
print_step "检查 Node.js..."
if ! check_command node; then
    print_install "Node.js (LTS)"
    brew install node
    if ! check_command node; then
        print_fail "Node.js 安装失败"
        exit 1
    fi
fi
print_ok "Node.js 已就绪: $(node -v)"

# ============================================
# 第五步：检查并安装 pnpm
# ============================================
print_step "检查 pnpm..."
if ! check_command pnpm; then
    print_install "pnpm"
    brew install pnpm
    if ! check_command pnpm; then
        # 备选方案
        npm install -g pnpm
    fi
    if ! check_command pnpm; then
        print_fail "pnpm 安装失败"
        exit 1
    fi
fi
print_ok "pnpm 已就绪: $(pnpm -v)"

# ============================================
# 第六步：检查并安装 MySQL
# ============================================
print_step "检查 MySQL..."
if ! check_command mysql; then
    print_install "MySQL"
    brew install mysql
    if ! check_command mysql; then
        print_fail "MySQL 安装失败"
        exit 1
    fi
fi
print_ok "MySQL 客户端已就绪"

echo ""
echo -e "${GREEN}${BOLD}✓ 所有系统依赖检查完毕${NC}"
echo ""

# ============================================
# 第七步：检查 MySQL 服务并初始化数据库
# ============================================
echo -e "${CYAN}${BOLD}【第二步】数据库初始化${NC}"
echo ""

print_step "检查 MySQL 服务状态..."
if ! mysqladmin ping -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" --silent 2>/dev/null; then
    print_warn "MySQL 服务未运行，尝试启动..."
    if [[ "$OSTYPE" == "darwin"* ]]; then
        brew services start mysql 2>/dev/null || true
    else
        sudo systemctl start mysql 2>/dev/null || sudo service mysql start 2>/dev/null || true
    fi
    sleep 3
    if ! mysqladmin ping -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" --silent 2>/dev/null; then
        print_fail "MySQL 服务启动失败，请手动启动 MySQL"
        echo -e "${YELLOW}  提示: brew services start mysql${NC}"
        exit 1
    fi
fi
print_ok "MySQL 服务运行中"

# 检查 --reinit-db 参数
REINIT_DB=false
for arg in "$@"; do
    if [ "$arg" = "--reinit-db" ]; then
        REINIT_DB=true
    fi
done

if [ "$REINIT_DB" = true ]; then
    print_warn "检测到 --reinit-db 参数，正在重新初始化数据库..."
    mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" -e "DROP DATABASE IF EXISTS $DB_NAME;" 2>/dev/null
    echo -e "${MAGENTA}  ⬇${NC} 导入 init.sql ..."
    mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" --default-character-set=utf8mb4 < "$SQL_DIR/init.sql"
    echo -e "${MAGENTA}  ⬇${NC} 导入 data.sql ..."
    mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" --default-character-set=utf8mb4 "$DB_NAME" < "$SQL_DIR/data.sql"
    print_ok "数据库重新初始化完成"
else
    print_step "检查数据库 $DB_NAME ..."
    if ! mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" -e "USE $DB_NAME;" 2>/dev/null; then
        print_warn "数据库 $DB_NAME 不存在，正在创建并导入数据..."
        echo -e "${MAGENTA}  ⬇${NC} 导入 init.sql ..."
        mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" --default-character-set=utf8mb4 < "$SQL_DIR/init.sql"
        echo -e "${MAGENTA}  ⬇${NC} 导入 data.sql ..."
        mysql -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASS" --default-character-set=utf8mb4 "$DB_NAME" < "$SQL_DIR/data.sql"
        print_ok "数据库初始化完成"
    else
        print_ok "数据库 $DB_NAME 已存在 (使用 --reinit-db 可重新导入数据)"
    fi
fi

echo ""

# ============================================
# 第八步：检查端口占用并清理
# ============================================
echo -e "${CYAN}${BOLD}【第三步】端口检查${NC}"
echo ""

kill_port() {
    local port=$1
    local name=$2
    local pids=$(lsof -ti:"$port" 2>/dev/null || true)
    if [ -n "$pids" ]; then
        print_warn "端口 $port ($name) 被占用，正在强制释放..."
        echo "$pids" | xargs kill -9 2>/dev/null || true
        sleep 1
        # 确认端口已释放
        if lsof -ti:"$port" >/dev/null 2>&1; then
            print_fail "端口 $port 释放失败，请手动处理"
            exit 1
        fi
        print_ok "端口 $port 已释放"
    else
        print_ok "端口 $port ($name) 可用"
    fi
}

kill_port "$BACKEND_PORT" "后端"
kill_port "$ADMIN_PORT" "管理端"
kill_port "$FRONTEND_PORT" "用户端"

echo ""

# ============================================
# 第九步：安装项目依赖
# ============================================
echo -e "${CYAN}${BOLD}【第四步】安装项目依赖${NC}"
echo ""

# 后端编译
print_step "检查后端依赖..."
cd "$BACKEND_DIR"
if [ ! -d "target/classes" ]; then
    print_warn "正在编译后端项目（首次可能较慢）..."
    mvn clean compile -q 2>&1
fi
print_ok "后端依赖就绪"

# 管理端依赖
print_step "检查管理端依赖..."
cd "$ADMIN_DIR"
if [ ! -d "node_modules" ]; then
    print_warn "正在安装管理端依赖..."
    pnpm install 2>&1
fi
print_ok "管理端依赖就绪"

# 用户端依赖
print_step "检查用户端依赖..."
cd "$FRONTEND_DIR"
if [ ! -d "node_modules" ]; then
    print_warn "正在安装用户端依赖..."
    pnpm install 2>&1
fi
print_ok "用户端依赖就绪"

echo ""

# ============================================
# 第十步：启动所有服务
# ============================================
echo -e "${CYAN}${BOLD}【第五步】启动服务${NC}"
echo ""

# 清空旧日志
> "$LOGS_DIR/backend.log"
> "$LOGS_DIR/admin.log"
> "$LOGS_DIR/frontend.log"

# 启动后端
echo -e "${BLUE}[启动]${NC} 后端服务 (Spring Boot)..."
cd "$BACKEND_DIR"
mvn spring-boot:run 2>&1 | tee "$LOGS_DIR/backend.log" &
BACKEND_PID=$!
echo $BACKEND_PID > "$BACKEND_PID_FILE"

sleep 2

# 启动管理端
echo -e "${BLUE}[启动]${NC} 管理端前端..."
cd "$ADMIN_DIR"
pnpm dev 2>&1 | tee "$LOGS_DIR/admin.log" &
ADMIN_PID=$!
echo $ADMIN_PID > "$ADMIN_PID_FILE"

sleep 1

# 启动用户端
echo -e "${BLUE}[启动]${NC} 用户端前端..."
cd "$FRONTEND_DIR"
pnpm dev 2>&1 | tee "$LOGS_DIR/frontend.log" &
FRONTEND_PID=$!
echo $FRONTEND_PID > "$FRONTEND_PID_FILE"

# ============================================
# 等待服务就绪
# ============================================
echo ""
echo -e "${YELLOW}等待服务启动...${NC}"

check_service() {
    local port=$1
    local name=$2
    local max_attempts=60
    local attempt=0

    while [ $attempt -lt $max_attempts ]; do
        if lsof -Pi :"$port" -sTCP:LISTEN -t >/dev/null 2>&1; then
            print_ok "$name 已就绪 (端口: $port)"
            return 0
        fi
        attempt=$((attempt + 1))
        sleep 1
    done
    print_fail "$name 启动超时，请查看日志: $LOGS_DIR/${3}.log"
    return 1
}

check_service "$BACKEND_PORT" "后端服务" "backend"
check_service "$ADMIN_PORT" "管理端" "admin"
check_service "$FRONTEND_PORT" "用户端" "frontend"

# ============================================
# 显示访问信息
# ============================================
echo ""
echo -e "${CYAN}${BOLD}╔════════════════════════════════════════════════════╗${NC}"
echo -e "${CYAN}${BOLD}║              🌐 服务访问信息                       ║${NC}"
echo -e "${CYAN}${BOLD}╠════════════════════════════════════════════════════╣${NC}"
echo -e "${CYAN}${BOLD}║${NC}                                                    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  ${GREEN}后端 API:${NC}   http://localhost:$BACKEND_PORT              ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  ${GREEN}管理端:${NC}     http://localhost:$ADMIN_PORT              ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  ${GREEN}用户端:${NC}     http://localhost:$FRONTEND_PORT              ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}                                                    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}╠════════════════════════════════════════════════════╣${NC}"
echo -e "${CYAN}${BOLD}║              👤 测试账号信息                       ║${NC}"
echo -e "${CYAN}${BOLD}╠════════════════════════════════════════════════════╣${NC}"
echo -e "${CYAN}${BOLD}║${NC}                                                    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  ${MAGENTA}角色${NC}        ${MAGENTA}用户名${NC}         ${MAGENTA}密码${NC}               ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  ────────────────────────────────────────────      ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  管理员      ${YELLOW}admin${NC}          ${YELLOW}123456${NC}             ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  管理员      ${YELLOW}manager${NC}        ${YELLOW}123456${NC}             ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  志愿者      ${YELLOW}zhangsan${NC}       ${YELLOW}123456${NC}   (张三)    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  志愿者      ${YELLOW}lisi${NC}           ${YELLOW}123456${NC}   (李四)    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  志愿者      ${YELLOW}wangwu${NC}         ${YELLOW}123456${NC}   (王五)    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}  志愿者      ${YELLOW}zhaoliu${NC}        ${YELLOW}123456${NC}   (赵六)    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}║${NC}                                                    ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}╠════════════════════════════════════════════════════╣${NC}"
echo -e "${CYAN}${BOLD}║${NC}  ${YELLOW}按 Ctrl+C 停止所有服务${NC}                            ${CYAN}${BOLD}║${NC}"
echo -e "${CYAN}${BOLD}╚════════════════════════════════════════════════════╝${NC}"
echo ""

# ============================================
# 保持前台运行，实时显示日志（含错误）
# 使用 tail -f 交错输出三个服务的日志
# ============================================
echo -e "${CYAN}${BOLD}━━━━━━━━━━━━━━━━ 实时日志输出 ━━━━━━━━━━━━━━━━${NC}"
echo ""

tail -f "$LOGS_DIR/backend.log" 2>/dev/null | sed "s/^/$(printf "${GREEN}[后端]${NC} ")/" &
TAIL_BACKEND_PID=$!
tail -f "$LOGS_DIR/admin.log" 2>/dev/null | sed "s/^/$(printf "${BLUE}[管理端]${NC} ")/" &
TAIL_ADMIN_PID=$!
tail -f "$LOGS_DIR/frontend.log" 2>/dev/null | sed "s/^/$(printf "${YELLOW}[用户端]${NC} ")/" &
TAIL_FRONTEND_PID=$!

wait
