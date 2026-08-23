package com.aaharrx.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class InteractionResponse {
    @SerializedName("riskLevel")
    private String riskLevel;
    
    @SerializedName("detectedFood")
    private String detectedFood;
    
    @SerializedName("detectedDrug")
    private String detectedDrug;
    
    @SerializedName("localizedHeadline")
    private String localizedHeadline;
    
    @SerializedName("clinicalExplanation")
    private String clinicalExplanation;
    
    @SerializedName("dietaryAction")
    private String dietaryAction;
    
    @SerializedName("scientificReferences")
    private List<String> scientificReferences;

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getDetectedFood() { return detectedFood; }
    public void setDetectedFood(String detectedFood) { this.detectedFood = detectedFood; }

    public String getDetectedDrug() { return detectedDrug; }
    public void setDetectedDrug(String detectedDrug) { this.detectedDrug = detectedDrug; }

    public String getLocalizedHeadline() { return localizedHeadline; }
    public void setLocalizedHeadline(String localizedHeadline) { this.localizedHeadline = localizedHeadline; }

    public String getClinicalExplanation() { return clinicalExplanation; }
    public void setClinicalExplanation(String clinicalExplanation) { this.clinicalExplanation = clinicalExplanation; }

    public String getDietaryAction() { return dietaryAction; }
    public void setDietaryAction(String dietaryAction) { this.dietaryAction = dietaryAction; }

    public List<String> getScientificReferences() { return scientificReferences; }
    public void setScientificReferences(List<String> scientificReferences) { this.scientificReferences = scientificReferences; }
}
