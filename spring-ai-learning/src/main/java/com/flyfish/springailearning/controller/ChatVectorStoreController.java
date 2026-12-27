package com.flyfish.springailearning.controller;

import com.flyfish.springailearning.service.OrderTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Stream;

/**
 * @RestController 的 value 只是 Bean 名称,不是 URL 前缀;
 * URL 前缀要用 @RequestMapping,否则这里的 /chat 会和 ChatController 的 /chat 冲突。
 */
@RestController
@RequestMapping("/vectorStore")
public class ChatVectorStoreController {

    private final ChatClient chatClient;
    private final OrderTools orderTools;

    public ChatVectorStoreController(ChatClient.Builder builder, OrderTools orderTools, SessionService sessionService, VectorStore vectorStore) {

        this.orderTools = orderTools;

        // SessionAdvisors.build() 返回一组 Advisor(List),需与 RAG 问答 Advisor 合并后再传入
        List<Advisor> sessionAdvisors = SessionAdvisors.builder(sessionService).build();
        Advisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore).build();
        Advisor[] allAdvisors = Stream.concat(sessionAdvisors.stream(), Stream.of(questionAnswerAdvisor))
                .toArray(Advisor[]::new);

        this.chatClient = builder
                .defaultTools(orderTools)
                .defaultAdvisors(allAdvisors)
                .build();
    }

    @GetMapping("/chat")
    public String sendMessage(@RequestParam String message,
                              @RequestParam(defaultValue = "1") String sessionId){
        return chatClient.prompt() //创建一次对话
                .user(message)     //用户输入
                .advisors(SessionAdvisors.session(sessionId)) //同一 sessionId 延续上下文,必须传,否则抛 IllegalArgumentException
                .call()            //同步调用
                .content();
    }
}
