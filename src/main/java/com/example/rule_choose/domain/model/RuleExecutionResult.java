package com.example.rule_choose.domain.model;

/**
 * 规则执行结果
 * 统一封装规则执行结果
 */
public class RuleExecutionResult {
    private String ruleName;
    private ExecutionStatus status;
    private Object businessResult;
    private long executionTime;
    private String errorMessage;

    public RuleExecutionResult(String ruleName, ExecutionStatus status) {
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

    public static RuleExecutionResult success(String ruleName, Object result, long executionTime) {
        RuleExecutionResult r = new RuleExecutionResult(ruleName, ExecutionStatus.SUCCESS);
        r.setBusinessResult(result);
        r.setExecutionTime(executionTime);
        return r;
    }

    public static RuleExecutionResult failure(String ruleName, String errorMessage) {
        RuleExecutionResult r = new RuleExecutionResult(ruleName, ExecutionStatus.FAILED);
        r.setErrorMessage(errorMessage);
        return r;
    }
}
