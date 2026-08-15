package com.tabmind.backend.controller;

import com.tabmind.backend.service.GeminiService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final GeminiService geminiService;

    public AiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public record ProcessRequest(@NotBlank String title, @NotBlank String content) {}

    @PostMapping("/process")
    public GeminiService.AiResult process(@Valid @RequestBody ProcessRequest request) {
        return geminiService.process(request.title(), request.content());
    }
}
