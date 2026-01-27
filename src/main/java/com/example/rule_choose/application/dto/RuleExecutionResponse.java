package com.example.rule_choose.application.dto;

import com.example.rule_choose.domain.model.ExecutionStatus;

/**
 * 规则执行响应DTO
 */
public class RuleExecutionResponse {
    private String ruleName;
    private ExecutionStatus status;
    private Object businessResult;
    private long executionTime;
    private String errorMessage;

    public RuleExecutionResponse() {
    }

    public RuleExecutionResponse(String ruleName, ExecutionStatus status) {
        this.ruleName = ruleName;
        this.status = status;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }

    public Object getBusinessResult() {
        return businessResult;
    }

    public void setBusinessResult(Object businessResult) {
        this.businessResult = businessResult;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
