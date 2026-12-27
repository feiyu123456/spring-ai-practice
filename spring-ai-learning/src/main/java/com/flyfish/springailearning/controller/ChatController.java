package com.flyfish.springailearning.controller;

import com.flyfish.springailearning.service.OrderTools;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final OrderTools orderTools;

    public ChatController(ChatClient.Builder builder, OrderTools orderTools) {

        this.orderTools = orderTools;
        this.chatClient = builder
                .defaultTools(orderTools)
                .build();
    }

    @GetMapping("/chat")
    public String sendMessage(@RequestParam String message){
        return chatClient.prompt() //创建一次对话
                .user(message)     //用户输入
                .call()            //同步调用
                .content();
    }

    // produces 显式声明字符集:流式响应若不带 charset,浏览器会按本地默认编码(如 GBK)解码 UTF-8 字节,导致中文乱码
    @GetMapping(value = "/chat/stream", produces = "text/html;charset=UTF-8")
    public Flux<String> streamMessages(@RequestParam String message){
        return chatClient.prompt() //创建一次对话
                .user(message)     //用户输入
                .stream()          //流式调用
                .content();
    }

    @GetMapping("/poet")
    public String poet(@RequestParam String topic){
        return chatClient.prompt()
                .system("你是一位资深Java技术作家，文风幽默") //系统人设
                .user(u -> u.text("写一首关于{topic}的无言打油诗，结尾埋一个Java梗！").param("topic", topic))
                .call()
                .content();
    }

    public record Person(String name, String age, List<String> roles) {
    }

    @GetMapping("/person")
    public Person getPersonInfo(@RequestParam String name) {
        return chatClient.prompt()
                .user("查询关于名人" + name + "个人资料，返回其笔名，年龄和3个身份")
                .call()
                .entity(Person.class); //直接映射为Java对象
    }

    @GetMapping("/agent")
    public String agent(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }


}
