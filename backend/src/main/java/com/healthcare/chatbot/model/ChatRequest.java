package com.healthcare.chatbot.model;

import java.util.HashMap;
import java.util.Map;

public class ChatRequest {
    private final String needHelp;
    private final String gender;
    private final String age;
    private final String disease;
    private final String since;
    private final String severity;

    public ChatRequest(String needHelp, String gender, String age, String disease, String since, String severity) {
        this.needHelp = needHelp;
        this.gender = gender;
        this.age = age;
        this.disease = disease;
        this.since = since;
        this.severity = severity;
    }

    public String getNeedHelp() { return needHelp; }
    public String getGender() { return gender; }
    public String getAge() { return age; }
    public String getDisease() { return disease; }
    public String getSince() { return since; }
    public String getSeverity() { return severity; }

    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>();
        map.put("needHelp", this.needHelp);
        map.put("gender", this.gender);
        map.put("age", this.age);
        map.put("disease", this.disease);
        map.put("since", this.since);
        map.put("severity", this.severity);
        return map;
    }
}
