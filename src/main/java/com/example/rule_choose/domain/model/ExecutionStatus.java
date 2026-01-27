package com.example.rule_choose.domain.model;

/**
 * 规则执行状态枚举
 */
public enum ExecutionStatus {
    PENDING,      // 待执行
    SUCCESS,      // 执行成功
    FAILED,       // 执行失败
    SKIPPED       // 跳过
}
