package com.flyfish.springailearning.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionRepository;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ChatMemory / MessageWindowChatMemory 已在 Spring AI 2.1.0 弃用(forRemoval),3.0 移除。
 * 新方案是 Session Memory:这里只声明会话的存储位置,
 * SessionService 由 Spring AI 自动配置在此仓库之上创建。
 * 使用时给 ChatClient 挂上 SessionAdvisors,并传 SessionAdvisors.session("会话ID")。
 */
@Configuration
public class CustomConfig {

    /**
     * 内存版会话仓库:重启即丢失、不跨实例共享。
     * 需要持久化时改用 spring-ai-starter-model-session-jdbc(支持 PostgreSQL/MySQL/H2 等)。
     */
    @Bean
    public SessionRepository sessionRepository() {
        return InMemorySessionRepository.builder().build();
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
