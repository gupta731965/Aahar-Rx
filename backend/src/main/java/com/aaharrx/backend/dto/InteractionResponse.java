package com.aaharrx.backend.dto;

import java.util.List;

public record InteractionResponse(
    String riskLevel,           // SAFE, MODERATE, CRITICAL
    String detectedFood,
    String detectedDrug,
    String localizedHeadline,
    String clinicalExplanation,
    String dietaryAction,
    List<String> scientificReferences
) {}
