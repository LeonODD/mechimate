# MechiMate 智能迎新系统

> 武汉理工大学机电工程学院智能迎新系统，为新生提供一站式入学咨询服务。

## 功能特点

- 🤖 **AI智能答疑** - 基于RAG技术的智能问答系统
- 📋 **入学流程** - 详细的报到流程指引
- 🏫 **专业介绍** - 机电学院各专业详细介绍
- ❓ **常见问题** - FAQ知识库查询
- 💬 **讨论区** - 新生交流社区

## 技术栈

### 前端
- Vue 3 + Vite
- Element Plus
- Vue Router

### 后端
- Spring Boot 3.2
- Spring Data JPA
- MySQL 8.0+
- LangChain4j (RAG)

## 快速开始

### 1. 环境要求
- Java 17+
- Node.js 18+
- MySQL 8.0+

### 2. 配置

```bash
# 运行配置脚本
setup.bat  # Windows
./setup.sh # Linux/Mac
```

编辑 `backend/src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    username: your_db_username
    password: your_db_password

ai:
  api-key: your_dashscope_api_key
```

### 3. 导入数据库
```sql
source database/init.sql
```

### 4. 启动服务

**后端**
```bash
cd backend
mvn spring-boot:run
```

**前端**
```bash
cd frontend
npm install
npm run dev
```

## 访问地址
- 前端: http://localhost:5173
- 后端API: http://localhost:8080
- Swagger文档: http://localhost:8080/swagger-ui.html

## 项目结构

```
mechimate/
├── backend/          # 后端服务
├── frontend/         # 前端应用
├── database/         # 数据库脚本
├── knowledge_base/   # RAG知识库
├── setup.bat         # Windows配置脚本
└── setup.sh          # Linux/Mac配置脚本
```

## License

MIT License
