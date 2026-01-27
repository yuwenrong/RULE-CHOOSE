package com.example.rule_choose.domain.specification;

import com.example.rule_choose.domain.model.RuleExecutionContext;
import org.jeasy.rules.api.Rule;

import java.util.List;

/**
 * 规则过滤器接口
 * 职责：根据业务条件筛选出符合要求的候选规则
 */
@FunctionalInterface
public interface RuleFilter {
    /**
     * 筛选符合业务条件的规则
     * @param rules 所有规则
     * @param context 执行上下文
     * @return 符合条件的规则列表
     */
    List<Rule> filter(List<Rule> rules, RuleExecutionContext context);

    /**
     * 默认过滤器：筛选所有启用的规则
     */
    static RuleFilter enabledRulesFilter() {
        return (rules, context) -> rules.stream()
                .filter(rule -> !Boolean.FALSE.equals(rule.getDescription())) // 描述中可包含启用标记
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 组合多个过滤器
     */
    default RuleFilter and(RuleFilter other) {
        return (rules, context) -> other.filter(this.filter(rules, context), context);
    }

    /**
     * 组合多个过滤器（或逻辑）
     */
    default RuleFilter or(RuleFilter other) {
        return (rules, context) -> {
            List<Rule> filtered1 = this.filter(rules, context);
            List<Rule> filtered2 = other.filter(rules, context);
            return filtered1.stream()
                    .filter(rule -> filtered2.contains(rule))
                    .distinct()
                    .collect(java.util.stream.Collectors.toList());
        };
    }
}
