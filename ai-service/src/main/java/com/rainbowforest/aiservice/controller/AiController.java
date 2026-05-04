package com.rainbowforest.aiservice.controller;

import com.rainbowforest.aiservice.dto.ChatRequest;
import com.rainbowforest.aiservice.dto.ChatResponse;
import com.rainbowforest.aiservice.service.ProductSearchAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class AiController {

    @Autowired
    private ProductSearchAIService productSearchAIService;

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return productSearchAIService.processCustomerChat(request.getMessage());
    }
}
