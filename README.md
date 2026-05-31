# Argus RAG Core

零认证、开箱即用的 RAG 知识库问答系统，从 [Argus](https://github.com/argus-dashboard/argus) 剥离而来。

## 功能

- **📄 文档管理** — 上传 / 预览 / 删除，支持 txt / md / pdf / docx
- **🔍 知识库问答** — 流式问答（SSE），检索增强生成，引用溯源
- **⚡ 自动 ETL** — 上传后自动：解析 → 清洗 → 分块 → 向量化 → 索引

## 快速开始

### 环境要求

- JDK 21
- PostgreSQL 16+（需 pgvector 扩展）
- Elasticsearch 8.x（需 IK 分词器）
- MinIO（对象存储）
- DashScope API Key

### 启动中间件

```bash
docker compose -f deploy/docker-compose.yml up -d
```

### 配置

复制并编辑 `src/main/resources/application-local.yml`：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/dd_rag
    username: your_username
    password: your_password
```

设置环境变量：

```bash
export DASHSCOPE_API_KEY=sk-your-key
```

### 启动

```bash
./mvnw spring-boot:run
```

打开 `http://localhost:8080/index.html`。

## 与原项目区别

- ❌ 移除：用户注册/登录、JWT 认证、群组协作、权限管理
- ✅ 保留：文档生命周期、ETL 流水线、RAG 问答
- 🔑 零认证：所有请求自动使用默认用户，无需登录

## 技术栈

Spring Boot 3.5 · MyBatis-Plus · PostgreSQL + pgvector · Elasticsearch · MinIO · Spring AI Alibaba (DashScope)

## License

Apache 2.0
