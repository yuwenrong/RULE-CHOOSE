package com.example.rule_choose.application.dto;

import java.util.Map;

/**
 * 规则执行请求DTO
 */
public class RuleExecutionRequest {
    private String businessType;
    private Map<String, Object> facts;

    public RuleExecutionRequest() {
    }

    public RuleExecutionRequest(String businessType, Map<String, Object> facts) {
        this.businessType = businessType;
        this.facts = facts;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public Map<String, Object> getFacts() {
        return facts;
    }

    public void setFacts(Map<String, Object> facts) {
        this.facts = facts;
    }
}
