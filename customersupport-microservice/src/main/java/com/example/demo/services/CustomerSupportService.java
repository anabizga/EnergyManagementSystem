package com.example.demo.services;

import org.springframework.stereotype.Service;

@Service
public class CustomerSupportService {

    private final RuleBasedService ruleBasedService;
    private final GeminiAIService aiService;

    public CustomerSupportService(RuleBasedService ruleBasedService, GeminiAIService aiService) {
        this.ruleBasedService = ruleBasedService;
        this.aiService = aiService;
    }

    public String handleUserMessage(String message) {
        String ruleResponse = ruleBasedService.tryMatchRule(message);
        if (ruleResponse != null) {
            return ruleResponse;
        }

        return aiService.askGemini(message);
    }
}

