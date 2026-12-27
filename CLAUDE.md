# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 仓库布局

两个**相互独立**的 Maven 项目（无聚合父 pom，各自带 mvnw wrapper），均为 Spring Boot 4.2.1 + Spring AI 2.1.0 BOM + Java 17，groupId `com.flyfish`：

- **spring-ai-learning** — Spring AI 能力演示/学习应用（web，默认端口 8080）
- **spring-ai-mcp-server** — 独立的 MCP Server（spring-ai-starter-mcp-server-webmvc，端口 9090）

## 常用命令

分别进入项目目录执行。Windows PowerShell 用 `.\mvnw.cmd`，Git Bash 用 `./mvnw`。

```powershell
.\mvnw.cmd compile          # 编译
.\mvnw.cmd package          # 打包

# 运行 MCP Server（端口 9090，无外部依赖）
cd spring-ai-mcp-server; .\mvnw.cmd spring-boot:run

# 运行 learning 应用（端口 8080）
cd spring-ai-learning; .\mvnw.cmd spring-boot:run
```

- **启动顺序**：先启动 spring-ai-mcp-server，再启动 spring-ai-learning —— learning 的 application.yaml 把 MCP 客户端指向 `http://localhost:9090`。
- **环境变量**：learning 的 application.yaml 全部经 `${...}` 引用且无默认值，缺失时启动失败。`LLM_API_KEY` / `LLM_URL` / `LLM_MODEL` 是对话模型（OpenAI 兼容端点，不限于真 OpenAI）；`ALI_EMBEDDING_LLM_URL` / `ALI_EMBEDDING_LLM_API_KEY` 是 embedding 模型（阿里，model 固定 text-embedding-v4）。
- **无测试代码**（不存在 src/test），无 lint 配置。

## 架构

### 两个应用的协作关系

spring-ai-learning 是 MCP **客户端**：`ChatMcpServerController` 注入 `ToolCallbackProvider`（由 yaml 中 `spring.ai.mcp.client.streamable-http.connections.order-server` 自动装配），把远程 MCP Server 的工具挂到 ChatClient 上。spring-ai-mcp-server 用 `@McpTool` 注解（`McpOrderTools`）在 9090 端口暴露工具。

### spring-ai-learning：一个应用并行演示四条能力线

每个 Controller 各自通过注入的 `ChatClient.Builder` 构建一个独立的 ChatClient（不同的 defaultTools/defaultAdvisors 组合）——这是本项目的基本模式：

| Controller | 能力 | 端点 |
|---|---|---|
| ChatController | 同步/流式调用、system prompt + 占位符、结构化输出（`.entity()`） | `/chat`、`/chat/stream`、`/poet`、`/person` |
| ChatSessionController | Session Memory 多轮会话 | `/memory` |
| ChatVectorStoreController | RAG（QuestionAnswerAdvisor）+ 会话 | `/vectorStore/chat` |
| ChatMcpServerController | 调用远程 MCP Server 工具 | `/mcp/chat` |

所有 Controller 都注册了本地工具 `OrderTools`（`@Tool`/`@ToolParam` 注解，内存假数据）。

- **RAG 数据摄入**：`IngestService` 在 `@PostConstruct` 时用相对路径 `spring-ai-learning/FlyingFish相关介绍.txt` 读文件（TikaDocumentReader → TokenTextSplitter → VectorStore）。**工作目录必须是仓库根**，否则文件找不到、启动失败；从 spring-ai-learning 目录内运行时路径不成立。
- **内存实现**：`CustomConfig` 声明 `InMemorySessionRepository` 和 `SimpleVectorStore`，重启即丢、不跨实例共享。换持久化实现（如 spring-ai-starter-model-session-jdbc）时改这里的 Bean。

### Spring AI 2.1.0 踩坑记录（源码注释已沉淀，改代码时保持）

- `ChatMemory`/`MessageWindowChatMemory` 已弃用（3.0 移除），一律用 Session Memory：`SessionAdvisors.builder(sessionService).build()` + 请求时 `.advisors(SessionAdvisors.session(sessionId))`。带 session advisor 的 ChatClient 若请求不传 sessionId 会抛 IllegalArgumentException。
- `SessionAdvisors.builder().build()` 返回 `List<Advisor>`；要与 RAG advisor 合并后再传 `defaultAdvisors(...)`（见 ChatVectorStoreController）。
- `@RestController("xxx")` 的 value 是 Bean 名称而不是 URL 前缀；URL 前缀必须用 `@RequestMapping`，否则与 `ChatController` 的路径冲突（ChatVectorStoreController 顶部注释记录了此坑）。
- 流式端点必须显式 `produces = "text/html;charset=UTF-8"`，否则浏览器按本地默认编码（GBK）解码 UTF-8 字节导致中文乱码。
