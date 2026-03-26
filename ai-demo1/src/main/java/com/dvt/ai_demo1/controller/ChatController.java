package com.dvt.ai_demo1.controller;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.ai.zhipuai.api.ZhiPuAiApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.Map;

@RestController
public class ChatController {

    private final ZhiPuAiChatModel chatModel;

    @Autowired
    public ChatController(ZhiPuAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        var prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }

    @GetMapping("/ai/generate2")
    public Map generate2(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(message,
                ZhiPuAiChatOptions.builder()
                        .model(ZhiPuAiApi.ChatModel.GLM_4_Flash.getValue())
                        .temperature(0.7d)
                        .user("Stone")
                        .build()
        );

        Generation generation = chatModel.call(prompt).getResult();
        return Map.of("generation", generation == null ? "" : generation.getOutput().getText());
    }

    @GetMapping("/ai/childGenerate")
    public Map childJokeGenerate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(
                Arrays.asList(new SystemMessage("你现在是一个专注于给3-5岁儿童聊天的助手"), new UserMessage(message)),
                ZhiPuAiChatOptions.builder()
                        .model(ZhiPuAiApi.ChatModel.GLM_4_Flash.getValue())
                        .temperature(0.7d)
                        .user("Stone")
                        .build()
        );
        Generation generation = chatModel.call(prompt).getResult();
        return Map.of("generation", generation == null ? "" : generation.getOutput().getText());
    }

    @GetMapping(path = "/ai/roleChat")
    public String roleChat(@RequestParam(value = "personality", defaultValue = "温柔") String personality,
                           @RequestParam(value = "aiRole", defaultValue = "女朋友") String aiRole,
                           @RequestParam(value = "myRole", defaultValue = "男朋友") String myRole,
                           @RequestParam(value = "msg", defaultValue = "最近心情不好") String msg) {
        PromptTemplate promptTemplate = new PromptTemplate("我们现在开始角色扮演的聊天，你来扮演{personality}的{aiRole}, 我来扮演{myRole}");
        String text = promptTemplate.render(Map.of("personality", personality, "aiRole", aiRole, "myRole", myRole));
        Prompt prompt = new Prompt(new SystemMessage(text), new UserMessage(msg));

        Generation generation = chatModel.call(prompt).getResult();
        return generation == null ? "" : generation.getOutput().getText();
    }

    @GetMapping(path = "/ai/roleChat2")
    public String roleChat2(@RequestParam(value = "personality", defaultValue = "温柔") String personality,
                           @RequestParam(value = "aiRole", defaultValue = "女朋友") String aiRole,
                           @RequestParam(value = "myRole", defaultValue = "男朋友") String myRole,
                           @RequestParam(value = "msg", defaultValue = "最近心情不好") String msg) {
        SystemPromptTemplate promptTemplate = new SystemPromptTemplate("我们现在开始角色扮演的聊天，你来扮演{personality}的{aiRole}, 我来扮演{myRole}");
        Message systemMsg = promptTemplate.createMessage(Map.of("personality", personality, "aiRole", aiRole, "myRole", myRole));
        Prompt prompt = new Prompt(systemMsg, new UserMessage(msg));

        Generation generation = chatModel.call(prompt).getResult();
        return generation == null ? "" : generation.getOutput().getText();
    }




}

