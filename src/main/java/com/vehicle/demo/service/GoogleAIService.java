package com.vehicle.demo.service;

import org.springframework.beans.factory.annotation.Value;  // ✅ correct
import org.springframework.stereotype.Service;

@Service
public class GoogleAIService {

    @Value("${google.ai.key}")
    private String googleAiKey;

    public String getApiKey() {
        return googleAiKey;
    }
}