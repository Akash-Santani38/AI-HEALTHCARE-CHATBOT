package com.healthcare.chatbot.model;

public class ChatResponse {
    private String advice;
    private String precautions;
    private String foods;
    private String disease;
    private String severity;
    private String needMoreHelp;

    public ChatResponse(String advice, String precautions, String foods, String disease, String severity, String needMoreHelp) {
        this.advice = advice;
        this.precautions = precautions;
        this.foods = foods;
        this.disease = disease;
        this.severity = severity;
        this.needMoreHelp = needMoreHelp;
    }

    public String getAdvice() { return advice; }
    public String getPrecautions() { return precautions; }
    public String getFoods() { return foods; }
    public String getDisease() { return disease; }
    public String getSeverity() { return severity; }
    public String getNeedMoreHelp() { return needMoreHelp; }

    public void setAdvice(String advice) { this.advice = advice; }
    public void setPrecautions(String precautions) { this.precautions = precautions; }
    public void setFoods(String foods) { this.foods = foods; }
    public void setDisease(String disease) { this.disease = disease; }
    public void setSeverity(String severity) { this.severity = severity; }
    public void setNeedMoreHelp(String needMoreHelp) { this.needMoreHelp = needMoreHelp; }
}
