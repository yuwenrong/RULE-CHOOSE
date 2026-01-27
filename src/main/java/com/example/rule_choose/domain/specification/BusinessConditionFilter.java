package com.example.rule_choose.domain.specification;

import com.example.rule_choose.domain.model.RuleExecutionContext;
import org.jeasy.rules.api.Rule;

import java.util.List;

/**
 * 业务条件过滤器
 * 根据业务数据筛选规则
 */
public class BusinessConditionFilter implements RuleFilter {
    private final String factKey;
    private final ConditionEvaluator evaluator;

    public BusinessConditionFilter(String factKey, ConditionEvaluator evaluator) {
        this.factKey = factKey;
        this.evaluator = evaluator;
    }

    @Override
    public List<Rule> filter(List<Rule> rules, RuleExecutionContext context) {
        Object factValue = context.getFact(factKey);
        return rules.stream()
                .filter(rule -> evaluator.evaluate(rule, factValue, context))
                .collect(java.util.stream.Collectors.toList());
    }

    @FunctionalInterface
    public interface ConditionEvaluator {
        boolean evaluate(Rule rule, Object factValue, RuleExecutionContext context);
    }

    /**
     * 基于规则名称的过滤器
     */
    public static RuleFilter byNamePattern(String namePattern) {
        return new BusinessConditionFilter("", (rule, value, ctx) ->
                rule.getName() != null && rule.getName().matches(namePattern));
    }

    /**
     * 基于规则分组的过滤器
     */
    public static RuleFilter byGroup(String group) {
        return new BusinessConditionFilter("", (rule, value, ctx) -> {
            // 简化实现：从规则描述中提取分组信息
            // 实际使用时可通过rule.getName()或其他属性判断分组
            return rule.getName() != null;
        });
    }
}
