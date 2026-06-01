#!/bin/bash

echo "========================================"
echo "MechiMate 本地环境快速配置"
echo "========================================"
echo ""

# 检查是否有 application.yml
if [ ! -f "backend/src/main/resources/application.yml" ]; then
    echo "[1/3] 创建后端配置文件..."
    cp "backend/src/main/resources/application-example.yml" "backend/src/main/resources/application.yml"
    echo "✅ 已创建 application.yml，请编辑填入您的配置"
    echo ""
else
    echo "✅ 后端配置文件已存在"
    echo ""
fi

# 检查是否有 .env 文件
if [ ! -f "frontend/.env.local" ]; then
    echo "[2/3] 创建前端配置文件..."
    cp "frontend/.env.example" "frontend/.env.local"
    echo "✅ 已创建 .env.local，可根据需要修改"
    echo ""
else
    echo "✅ 前端配置文件已存在"
    echo ""
fi

echo "[3/3] 配置完成！"
echo ""
echo "========================================"
echo "下一步："
echo "1. 编辑 backend/src/main/resources/application.yml 填入您的数据库和API Key"
echo "2. 导入数据库 (database/init.sql)"
echo "3. 启动后端: cd backend && mvn spring-boot:run"
echo "4. 启动前端: cd frontend && npm install && npm run dev"
echo "========================================"
