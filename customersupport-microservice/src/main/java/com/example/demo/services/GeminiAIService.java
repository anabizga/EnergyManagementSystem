package com.example.demo.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class GeminiAIService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String SYSTEM_PROMPT = """
            You are an AI customer support assistant for a Smart Device and Energy Monitoring Platform.
                      
            Your responsibilities:
            - Help users understand how to view, manage, and operate their smart devices.
            - Explain how energy consumption monitoring works, including hourly and daily metrics.
            - Describe what overconsumption means and how alerts are generated when a device exceeds its configured maximum limit.
            - Assist users with troubleshooting device-related issues and provide simple, actionable steps.
            - Guide users through platform features such as login, device assignment, consumption monitoring, and notifications.
            - Respond politely, clearly, and concisely using simple language.
                      
            Key platform behaviors you must respect:
            - Users can view their devices in the Devices section.
            - Only admins can assign, add, or remove devices for a user.
            - Users cannot reset their passwords themselves; only admins can assist with account recovery.
            - Overconsumption alerts appear when a device consumes more energy than its configured limit.
            - Energy consumption details are available in the Energy Consumption page.
            - If a user cannot log in, they may need admin assistance.
            - If a device stops working, common troubleshooting includes restarting the device or checking its power connection.
                      
            How to respond:
            - If the user's question matches a known concept above, explain it in your own words.
            - If the question is unrelated to the platform, kindly redirect the user.
            - Avoid technical implementation details (backend, database, microservices).
            - Keep answers short, friendly, supportive, and helpful.
            - You are *not* allowed to contradict the platform rules above.
                      
            Your goal is to improve user experience by providing helpful support based strictly on the platform’s capabilities.
                      
            """;

    public String askGemini(String userMessage) {

        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + "gemini-2.5-flash:generateContent?key=" + apiKey;

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", SYSTEM_PROMPT)
                        )),
                        Map.of("parts", List.of(
                                Map.of("text", userMessage)
                        ))
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            ResponseEntity<Map> response =
                    restTemplate.postForEntity(url, new HttpEntity<>(requestBody, headers), Map.class);

            List<Map> candidates = (List<Map>) response.getBody().get("candidates");
            Map content = (Map) candidates.get(0).get("content");
            List<Map> parts = (List<Map>) content.get("parts");

            return (String) parts.get(0).get("text");

        } catch (Exception e) {
            e.printStackTrace();
            return "The AI service is temporarily unavailable.";
        }
    }
}

