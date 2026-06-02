# RAG Knowledge Base Q&A System

> 基于 Retrieval-Augmented Generation 的企业级知识库智能问答系统，支持多格式文档管理、自动 ETL 流水线、混合检索与流式 AI 对话。

---

## 关于本项目

本项目基于 Apache 2.0 开源的 [Argus](https://github.com/DevYangJC/Argus)（企业级 RAG 知识库平台）的核心模块进行二次开发与重构。选择在成熟项目基础上改造而非从零搭建，是为了将精力聚焦在理解 RAG 系统的完整链路和工程实践上。

**主要改动：**

- 🎨 **前端重写** — 暗色主题 → 浅色现代化界面，选文件即上传、拖拽上传、流式渲染动画
- 📦 **模块精简** — 移除原项目的用户认证、群组权限、JWT 等与 RAG 无关的模块，聚焦检索问答核心
- 🔧 **部署补齐** — 原项目缺失 docker-compose，补充了完整的一键启动方案（含 ES IK 分词器）
- 📝 **文档重写** — 技术文档中文化、架构图、API 表、检索流程图

**学习目标：**

通过这个项目深入理解 RAG 系统的完整链路——从文档解析、结构感知分块、双路混合检索、RRF 融合排序到 LLM 流式生成的全过程，以及 Spring AI、pgvector、Elasticsearch 等技术的工程实践。

---

## 特性亮点

### 🧠 智能检索
- **混合检索策略** — 向量语义检索（pgvector HNSW） + 关键词检索（Elasticsearch IK 分词），双通道互补
- **RRF 融合排序** — Reciprocal Rank Fusion 算法合并多路召回结果，配合指数饱和归一化，自动适配不同查询场景
- **查询规划** — LLM 驱动的 Query Planning，将用户自然语言问题拆解为多条检索语句，提升召回覆盖度
- **证据评估** — 根据双通道命中情况与评分分布，自动判定证据充分度（SUFFICIENT / PARTIAL / WEAK / NONE），指导 LLM 审慎作答

### ⚡ 文档 ETL 流水线
- **多格式解析** — 支持 PDF、DOCX、Markdown、TXT，自动检测编码
- **结构感知分块** — 保留文档层级结构（标题/段落），基于 token 数控制切片大小，相邻切片重叠窗口
- **自动向量化** — 上传后异步触发：解析 → 清洗 → 分块 → Embedding → 写入 pgvector + Elasticsearch 双索引
- **异常恢复** — 启动时自动扫描处理中断的文档，确保数据一致性

### 💬 AI 对话
- **流式问答（SSE）** — Server-Sent Events 实时推送，逐 token 输出，附带引用溯源
- **ReAct Agent** — 基于 Spring AI Alibaba Agent Framework，支持 Tool Calling，可自主决定是否检索知识库
- **会话记忆** — 短期记忆 Hook + 会话摘要压缩，平衡上下文长度与对话连贯性

### 📊 可观测性
- **LLM 用量追踪** — 记录每次调用的 Token 消耗与费用
- **可视化面板** — 用量趋势、模块分布、用户排名
- **请求日志** — AOP 切面记录操作日志与耗时

---

## 系统架构

```
┌─────────────────────────────────────────────────────────┐
│                    前端 (index.html)                      │
├─────────────────────────────────────────────────────────┤
│                   REST API / SSE                         │
├──────────┬──────────┬──────────┬──────────┬─────────────┤
│ 文档管理  │  RAG 问答 │ AI 助手  │ 用量统计  │  Knife4j    │
│ 模块      │  模块     │  模块    │  模块     │  API 文档   │
├──────────┴──────────┴──────────┴──────────┴─────────────┤
│                    Service 层                            │
│   DocumentUpload · QaChat · Assistant · LLM Usage       │
├─────────────────────────────────────────────────────────┤
│                    Engine 层                             │
│   ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│   │   PgVector    │  │ Elasticsearch│  │    MinIO     │  │
│   │  (向量检索)    │  │  (关键词检索)  │  │  (对象存储)   │  │
│   └──────────────┘  └──────────────┘  └──────────────┘  │
├─────────────────────────────────────────────────────────┤
│                  Infrastructure                          │
│   PostgreSQL 16 + pgvector · Elasticsearch 8 · MinIO    │
└─────────────────────────────────────────────────────────┘
```

### 检索流程详解

```
用户问题
  │
  ▼
Query Planning (LLM)         ← 将问题拆解为多条检索语句
  │
  ├──► PgVector 向量检索       ← HNSW 索引，余弦距离，Top-50
  │
  └──► Elasticsearch 关键词检索 ← IK 中文分词，Top-50
  │
  ▼
RRF 融合排序                   ← 1/(k+rank) 累加，指数饱和归一化
  │
  ▼
聚类分组 + 邻居窗口扩展         ← 连续切片聚合，上下文扩展
  │
  ▼
证据充分度评估                 ← 指导 LLM 回答策略
  │
  ▼
LLM 生成回答 + 引用溯源        ← 流式 SSE 输出
```

---

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 框架 | Spring Boot 3.5 | 应用核心框架 |
| ORM | MyBatis-Plus 3.5 | 数据库访问层 |
| 向量数据库 | PostgreSQL 16 + pgvector | HNSW 索引，余弦距离 |
| 搜索引擎 | Elasticsearch 8.x + IK | 中文分词，关键词检索 |
| 对象存储 | MinIO | 文档文件存储 |
| AI 平台 | Spring AI Alibaba (DashScope) | LLM 对话 + Embedding |
| AI Agent | Spring AI Alibaba Agent Framework | ReAct Agent 运行时 |
| 文档解析 | PDFBox 2.0 + Apache POI 5.4 | PDF / DOCX 解析 |
| API 文档 | Knife4j (OpenAPI 3) | 自动生成接口文档 |

---

## 快速开始

### 前置要求

- **Docker Desktop**（运行中间件）
- **JDK 21**（编译运行）
- **DashScope API Key**（阿里云灵积平台，[免费注册](https://dashscope.console.aliyun.com/)）

### 三步启动

```bash
# 1. 启动中间件（PostgreSQL + Elasticsearch + MinIO）
docker compose -f deploy/docker-compose.yml up -d

# 2. 复制配置文件，设置 API Key
cp application-local.yml.example src/main/resources/application-local.yml
export DASHSCOPE_API_KEY=sk-your-key

# 3. 启动应用
./mvnw spring-boot:run
```

浏览器打开 `http://localhost:8080/index.html`，上传文档后即可提问。

> 💡 **提示**：如果 8080 端口被占用，编辑 `application-local.yml` 修改 `server.port`。
>
> 💡 **提示**：首次启动 ES 时 IK 插件安装较慢，等待 `rag-elasticsearch` 容器 healthy 即可。

---

## 项目结构

```
src/main/java/com/liubohua0525/rag/
├── assistant/          # AI 助手模块
│   ├── agent/          #   ReAct Agent 工厂 & 知识库工具
│   ├── controller/     #   会话/对话 API
│   ├── memory/         #   短期记忆 Hook & 摘要压缩
│   └── service/        #   对话编排 & SSE 事件推送
├── common/             # 公共基础设施
│   ├── exception/      #   全局异常处理
│   ├── security/       #   用户上下文
│   └── log/            #   操作日志 AOP
├── document/           # 文档管理模块
│   ├── controller/     #   上传/下载/预览/删除 API
│   └── service/        #   分片上传 & 异步处理
├── engine/             # 检索引擎层
│   ├── elasticsearch/  #   ES 索引与关键词检索
│   ├── pgvector/       #   向量检索适配器
│   └── storage/        #   MinIO 对象存储适配器
├── ingestion/          # ETL 流水线
│   ├── service/        #   异步处理 & 事件监听
│   └── pipeline/       #   解析 → 清洗 → 分块流水线
├── metrics/            # LLM 用量统计
│   ├── collector/      #   用量采集
│   ├── cost/           #   费用计算
│   └── service/        #   统计查询
├── qa/                 # RAG 问答核心
│   ├── rag/            #   混合检索 & Query Planning
│   ├── service/        #   检索 & 对话服务
│   └── support/        #   引用组装 & 回答解析
└── support/            # 启动支撑（默认用户/数据初始化）
```

---

## API 概览

| 端点 | 方法 | 说明 |
|------|------|------|
| `/api/documents/upload` | POST | 上传文档 |
| `/api/documents` | GET | 文档列表 |
| `/api/documents/{id}` | DELETE | 删除文档 |
| `/api/documents/{id}/preview` | GET | 预览文档内容 |
| `/api/documents/{id}/download` | GET | 下载原始文件 |
| `/api/qa/ask` | POST | 知识库问答 |
| `/api/qa/stream-ask` | POST | 流式问答（SSE） |
| `/api/assistant/sessions` | GET | 助手会话列表 |
| `/api/assistant/chat/stream` | POST | 助手流式对话 |

> 启动后访问 `http://localhost:8080/doc.html` 查看完整 Knife4j 接口文档。

---

## License

Apache 2.0
