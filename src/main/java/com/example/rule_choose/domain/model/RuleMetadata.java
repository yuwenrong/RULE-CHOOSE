package com.example.rule_choose.domain.model;

import lombok.Data;

/**
 * 规则元数据
 * 用于规则排序和选择
 */
@Data
public class RuleMetadata {
    /**
     * 优先级（数值越小优先级越高）
     */
    private int priority;

    /**
     * 匹配度（0-1之间的浮点数）
     */
    private double matchScore;

    /**
     * 业务权重
     */
    private double businessWeight;

    /**
     * 执行耗时（毫秒）
     */
    private long executionTime;

    /**
     * 规则分组
     */
    private String group;

    public RuleMetadata() {
        this.priority = Integer.MAX_VALUE;
        this.matchScore = 0.0;
        this.businessWeight = 0.0;
        this.executionTime = 0L;
    }

    public RuleMetadata(int priority, double matchScore, double businessWeight) {
        this.priority = priority;
        this.matchScore = matchScore;
        this.businessWeight = businessWeight;
        this.executionTime = 0L;
    }
}
