package com.flyfish.springailearning.controller;

import com.flyfish.springailearning.service.OrderTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatMcpServerController {

    private final ChatClient chatClient;
    private final OrderTools orderTools;

    public ChatMcpServerController(ChatClient.Builder builder, OrderTools orderTools, ToolCallbackProvider mcpTools) {

        this.orderTools = orderTools;
        this.chatClient = builder
                .defaultTools(mcpTools)
                .defaultAdvisors(new SimpleLoggerAdvisor()) // DEBUG 级别下打印每次模型请求/响应(含工具调用入参与结果)
                .build();
    }

    @GetMapping("/mcp/chat")
    public String sendMcpChatMessage(@RequestParam String message){
        return chatClient.prompt() //创建一次对话
                .user(message)     //用户输入
                .call()            //同步调用
                .content();
    }
}
