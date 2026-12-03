package com.feedbridge.api.ai.controller;

import com.feedbridge.api.ai.dto.AiChatRequest;
import com.feedbridge.api.ai.dto.AiChatResponse;
import com.feedbridge.api.ai.service.AiChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiChatRestController {

    private final AiChatService aiChatService;

    public AiChatRestController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(
            @Valid @RequestBody AiChatRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(aiChatService.ask(authentication.getName(), request));
    }
    @org.springframework.web.bind.annotation.GetMapping("/forecast")
    public java.util.Map<String, Object> forecast(Authentication authentication) {
        return aiChatService.forecast(authentication.getName());
    }
    @PostMapping("/forecast/refresh")
    public java.util.Map<String, Object> refreshForecast(Authentication authentication) {
        return aiChatService.refreshForecast(authentication.getName());
    }
}
