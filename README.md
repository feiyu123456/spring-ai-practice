# spring-ai-practice

Spring AI 学习/实践仓库，基于 **Spring Boot 4.2.1 + Spring AI 2.1.0（Java 17）**，包含两个独立项目：

| 项目 | 说明 | 端口 |
|---|---|---|
| `spring-ai-learning` | Spring AI 能力演示应用：基础对话、Session Memory、RAG、MCP 客户端 | 8080 |
| `spring-ai-mcp-server` | 独立 MCP Server（streamable HTTP），暴露订单查询工具 | 9090 |

两个项目通过 MCP 串联：learning 作为 MCP 客户端连接本仓库的 mcp-server，把远程 `@McpTool` 工具挂到 ChatClient 上。

## 快速开始

### 1. 配置环境变量

`spring-ai-learning` 的 `application.yaml` 全部通过 `${...}` 引用、无默认值，启动前需设置：

| 变量 | 用途 |
|---|---|
| `LLM_URL` / `LLM_API_KEY` / `LLM_MODEL` | 对话模型（任意 OpenAI 兼容端点） |
| `ALI_EMBEDDING_LLM_URL` / `ALI_EMBEDDING_LLM_API_KEY` | Embedding 模型（阿里，model 固定 `text-embedding-v4`） |

PowerShell 示例：

```powershell
$env:LLM_URL = "https://..."
$env:LLM_API_KEY = "sk-..."
$env:LLM_MODEL = "..."
$env:ALI_EMBEDDING_LLM_URL = "https://..."
$env:ALI_EMBEDDING_LLM_API_KEY = "sk-..."
```

### 2. 启动 MCP Server

```powershell
cd spring-ai-mcp-server
.\mvnw.cmd spring-boot:run    # 端口 9090，无外部依赖
```

### 3. 启动 learning 应用

```powershell
cd spring-ai-learning
.\mvnw.cmd spring-boot:run    # 端口 8080
```

> ⚠️ RAG 语料按相对路径 `spring-ai-learning/FlyingFish相关介绍.txt` 读取（`IngestService` 启动时自动摄入），需保证**工作目录为仓库根**。若用 IDEA 启动，请把 Run Configuration 的 Working directory 设为仓库根，否则启动时会因找不到语料文件而失败。

启动后应用会自动把语料切块、向量化并写入内存向量库（`SimpleVectorStore`，重启即失）。

## 接口一览（spring-ai-learning）

| 端点 | 演示能力 |
|---|---|
| `GET /chat?message=` | 同步对话 + 本地工具调用（`@Tool` 订单查询） |
| `GET /chat/stream?message=` | 流式响应 `Flux<String>` |
| `GET /poet?topic=` | system prompt + `{topic}` 占位符 |
| `GET /person?name=` | 结构化输出：响应直接映射为 record |
| `GET /memory?sessionId=&message=` | Session Memory 多轮会话（同一 sessionId 延续上下文） |
| `GET /vectorStore/chat?message=&sessionId=` | RAG 问答（`QuestionAnswerAdvisor` + 向量库） |
| `GET /mcp/chat?message=` | 经 MCP 调用远程订单工具（如"查询订单 A003"） |

## 模块结构

```
spring-ai-practice/
├── spring-ai-learning/          # MCP 客户端 + 各能力演示
│   ├── controller/              # 每条能力线一个 Controller，各自构建 ChatClient
│   ├── service/                 # OrderTools(@Tool)、IngestService(RAG 摄入)
│   └── config/                  # InMemorySessionRepository、SimpleVectorStore
└── spring-ai-mcp-server/        # MCP Server
    └── McpOrderTools            # @McpTool 订单查询
```

## 学习笔记（Spring AI 2.1.0）

- **ChatMemory 已弃用**（3.0 移除）：改用 Session Memory —— 用 `SessionAdvisors.builder(sessionService).build()` 注册 Advisor，请求时传 `SessionAdvisors.session(sessionId)`；不传会抛 IllegalArgumentException。
- **`@RestController("xxx")` 的 value 是 Bean 名，不是 URL 前缀**：URL 前缀要用 `@RequestMapping`，否则会和其它 Controller 的路径冲突。
- **流式端点显式声明字符集**：`produces = "text/html;charset=UTF-8"`，否则浏览器按本地默认编码（GBK）解码 UTF-8 字节导致中文乱码。
- **内存实现重启即丢**：`InMemorySessionRepository` / `SimpleVectorStore` 仅适用于本地练习；生产应换 JDBC 等持久化实现，只需替换 `CustomConfig` 中的 Bean。
