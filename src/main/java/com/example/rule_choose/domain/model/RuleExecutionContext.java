package com.example.rule_choose.domain.model;

import java.util.Map;

/**
 * 规则执行上下文
 * 承载业务数据和执行状态
 */
public class RuleExecutionContext {
    private Map<String, Object> facts;
    private Object businessResult;
    private ExecutionStatus status;

    public RuleExecutionContext(Map<String, Object> facts) {
        this.facts = facts;
        this.status = ExecutionStatus.PENDING;
    }

    public Map<String, Object> getFacts() {
        return facts;
    }

    public void setFacts(Map<String, Object> facts) {
        this.facts = facts;
    }

    public Object getBusinessResult() {
        return businessResult;
    }

    public void setBusinessResult(Object businessResult) {
        this.businessResult = businessResult;
    }

    public ExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(ExecutionStatus status) {
        this.status = status;
    }

    public void putFact(String key, Object value) {
        facts.put(key, value);
    }

    public Object getFact(String key) {
        return facts.get(key);
    }
}
