package com.aaharrx.backend.service;

import com.aaharrx.backend.dto.InteractionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.google.genai.types.Schema;
import com.google.genai.types.Type;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class GeminiAnalysisService {
    private static final Logger log = LoggerFactory.getLogger(GeminiAnalysisService.class);

    private final Client geminiClient;
    private final String geminiModel;
    private final ObjectMapper objectMapper;

    public GeminiAnalysisService(Client geminiClient, String geminiModel, ObjectMapper objectMapper) {
        this.geminiClient = geminiClient;
        this.geminiModel = geminiModel;
        this.objectMapper = objectMapper;
    }

    public InteractionResponse analyzeInteraction(byte[] mealImageBytes, String mealMimeType, byte[] medicineImageBytes, String medicineMimeType, String language) {
        try {
            String reqLang = (language != null && !language.isBlank()) ? language : "en";
            String systemPrompt = """
                You are the Chief Clinical Pharmacologist and Ethnobotanist for Aahar-Rx.
                Your task is to analyze two input images:
                1. Image A: A photo of a meal plate (typically Indian/regional cuisine).
                2. Image B: A photo of a medicine strip, bottle, or prescription box.

                Perform the following:
                1. Vision OCR: Extract the active pharmaceutical salt(s) and dosage from Image B (e.g., "Metformin Hydrochloride 500mg", "Warfarin 5mg").
                2. Regional Food Identification: Identify key food items and bioactive ingredients from Image A (e.g., "Bitter Gourd / Karela", "Turmeric / Haldi Curry", "Amla", "Fenugreek / Methi").
                3. Interaction Analysis: Evaluate biochemical and pharmacological interactions between the detected bioactive food compounds and the drug.
                   - Critical Examples:
                     * Karela/Momordica charantia + Metformin/Sulfonylureas -> Synergistic hypoglycemic shock.
                     * Turmeric/Curcumin + Warfarin/Aspirin -> Platelet inhibition and hemorrhage risk.
                     * Garlic/Ginger (high dose) + Anticoagulants -> Bleeding risk.
                     * High Potassium foods + ACE Inhibitors / Spironolactone -> Hyperkalemia.
                4. Target Language: Generate all descriptive output in the requested language (%s: "en" for English, "hi" for Hindi).

                You MUST respond strictly in valid JSON with no Markdown wrapping:
                {
                  "riskLevel": "SAFE" | "MODERATE" | "CRITICAL",
                  "detectedFood": "Extracted food items",
                  "detectedDrug": "Extracted drug active ingredient",
                  "localizedHeadline": "One-line bold takeaway in target language",
                  "clinicalExplanation": "2-3 concise sentences explaining the mechanism in target language",
                  "dietaryAction": "Practical advice (e.g. adjust intake interval by 3 hours, avoid together) in target language",
                  "scientificReferences": ["Journal/Study name or AYUSH/PubMed reference"]
                }
                """.formatted(reqLang);

            Part mealImagePart = Part.fromBytes(mealImageBytes, mealMimeType);
            Part medicineImagePart = Part.fromBytes(medicineImageBytes, medicineMimeType);
            Part textPart = Part.fromText(systemPrompt);

            Content content = Content.fromParts(textPart, mealImagePart, medicineImagePart);

            Schema schema = Schema.builder()
                .type(Type.Known.OBJECT)
                .properties(Map.of(
                    "riskLevel", Schema.builder().type(Type.Known.STRING).description("Risk severity: SAFE, MODERATE, or CRITICAL").build(),
                    "detectedFood", Schema.builder().type(Type.Known.STRING).description("Identified food items from the meal image").build(),
                    "detectedDrug", Schema.builder().type(Type.Known.STRING).description("Identified drug/active salt from medicine image").build(),
                    "localizedHeadline", Schema.builder().type(Type.Known.STRING).description("One-line headline in the requested language").build(),
                    "clinicalExplanation", Schema.builder().type(Type.Known.STRING).description("Detailed clinical explanation of the interaction mechanism").build(),
                    "dietaryAction", Schema.builder().type(Type.Known.STRING).description("Actionable dietary recommendation").build(),
                    "scientificReferences", Schema.builder().type(Type.Known.ARRAY).items(Schema.builder().type(Type.Known.STRING).build()).description("List of scientific references or guidelines").build()
                ))
                .required(List.of("riskLevel", "detectedFood", "detectedDrug", "localizedHeadline", "clinicalExplanation", "dietaryAction", "scientificReferences"))
                .build();

            GenerateContentConfig config = GenerateContentConfig.builder()
                .responseMimeType("application/json")
                .responseSchema(schema)
                .temperature(0.0f)
                .build();

            GenerateContentResponse response = geminiClient.models.generateContent(geminiModel, content, config);
            
            return objectMapper.readValue(response.text(), InteractionResponse.class);
        } catch (Exception e) {
            log.error("Error analyzing interaction", e);
            throw new RuntimeException("Failed to analyze interaction with Gemini: " + e.getMessage(), e);
        }
    }
}
