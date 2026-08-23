package com.aaharrx.backend.controller;

import com.aaharrx.backend.dto.InteractionResponse;
import com.aaharrx.backend.service.GeminiAnalysisService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AnalyzeController {

    private final GeminiAnalysisService geminiAnalysisService;

    public AnalyzeController(GeminiAnalysisService geminiAnalysisService) {
        this.geminiAnalysisService = geminiAnalysisService;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InteractionResponse> analyze(
            @RequestParam(value = "meal_image", required = false) MultipartFile mealImageSnake,
            @RequestParam(value = "mealImage", required = false) MultipartFile mealImageCamel,
            @RequestParam(value = "medicine_image", required = false) MultipartFile medicineImageSnake,
            @RequestParam(value = "medicineImage", required = false) MultipartFile medicineImageCamel,
            @RequestParam(value = "language", defaultValue = "en") String language) {

        MultipartFile mealImage = mealImageSnake != null ? mealImageSnake : mealImageCamel;
        MultipartFile medicineImage = medicineImageSnake != null ? medicineImageSnake : medicineImageCamel;

        if (mealImage == null || mealImage.isEmpty() || medicineImage == null || medicineImage.isEmpty()) {
            throw new IllegalArgumentException("Both meal image and medicine image must be provided and not empty");
        }

        try {
            InteractionResponse response = geminiAnalysisService.analyzeInteraction(
                    mealImage.getBytes(),
                    mealImage.getContentType() != null ? mealImage.getContentType() : "image/jpeg",
                    medicineImage.getBytes(),
                    medicineImage.getContentType() != null ? medicineImage.getContentType() : "image/jpeg",
                    language
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "timestamp", Instant.now().toString(),
                "service", "aahar-rx-backend"
        ));
    }
}
