package com.vehicle.demo.controller;

import com.vehicle.demo.dto.ApiResponse;
import com.vehicle.demo.service.GoogleAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
public class ConfigController {

    @Autowired
    private GoogleAIService googleAiService;

    @GetMapping
    public ResponseEntity<?> getConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("googleApiKey", googleAiService.getApiKey());

        ApiResponse<Map<String, String>> response = new ApiResponse<>(true, "API Key info", config);
        return ResponseEntity.ok(response);
    }
}