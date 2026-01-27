package com.example.rule_choose.domain.service;

import com.example.rule_choose.domain.comparator.RuleComparator;
import com.example.rule_choose.domain.model.ExecutionStatus;
import com.example.rule_choose.domain.model.RuleExecutionContext;
import com.example.rule_choose.domain.model.RuleExecutionResult;
import com.example.rule_choose.domain.model.RuleMetadata;
import com.example.rule_choose.domain.specification.RuleFilter;
import org.jeasy.rules.api.*;
import org.jeasy.rules.core.DefaultRulesEngine;

import java.util.Map;
import java.util.Optional;

/**
 * 规则执行门面
 * 职责：
 * 1. 选择最优规则
 * 2. 执行规则
 * 3. 封装执行结果
 */
public class RuleExecutionFacade {
    private final RuleSelectionService selectionService;
    private final RulesEngine rulesEngine;

    public RuleExecutionFacade(RuleFilter ruleFilter, RuleComparator ruleComparator) {
        this.selectionService = new RuleSelectionService(ruleFilter, ruleComparator);
        this.rulesEngine = new DefaultRulesEngine();
    }

    public RuleExecutionFacade(RuleFilter ruleFilter, RuleComparator ruleComparator,
                              Map<Rule, RuleMetadata> metadataMap) {
        this.selectionService = new RuleSelectionService(ruleFilter, ruleComparator, metadataMap);
        this.rulesEngine = new DefaultRulesEngine();
    }

    public RuleExecutionFacade(RuleSelectionService selectionService, RulesEngine rulesEngine) {
        this.selectionService = selectionService;
        this.rulesEngine = rulesEngine;
    }

    /**
     * 执行最优规则
     * @param rules 规则集合
     * @param context 执行上下文
     * @return 执行结果
     */
    public RuleExecutionResult executeBestRule(Rules rules, RuleExecutionContext context) {
        // 1. 选择最优规则
        Optional<Rules> bestRulesOpt = selectionService.selectBestRuleAsRules(rules, context);

        if (bestRulesOpt.isEmpty()) {
            return RuleExecutionResult.failure("NO_RULE",
                    "No matching rule found for the given context");
        }

        Rules bestRules = bestRulesOpt.get();
        Rule bestRule = bestRules.iterator().next();

        // 2. 执行规则
        return executeRule(bestRule, context);
    }

    /**
     * 执行单个规则
     */
    public RuleExecutionResult executeRule(Rule rule, RuleExecutionContext context) {
        long startTime = System.currentTimeMillis();

        try {
            // 构建Facts
            Facts facts = new Facts();
            context.getFacts().forEach(facts::put);

            // 执行规则（需要用Rules包装单个Rule）
            rulesEngine.fire(new Rules(rule), facts);

            // 更新上下文
            context.setStatus(ExecutionStatus.SUCCESS);
            facts.forEach(fact -> context.putFact(fact.getName(), fact.getValue()));

            long executionTime = System.currentTimeMillis() - startTime;

            return RuleExecutionResult.success(
                    rule.getName(),
                    context.getBusinessResult(),
                    executionTime
            );

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            context.setStatus(ExecutionStatus.FAILED);

            RuleExecutionResult result = RuleExecutionResult.failure(
                    rule.getName(),
                    "Rule execution failed: " + e.getMessage()
            );
            result.setExecutionTime(executionTime);
            return result;
        }
    }

    /**
     * 获取选择服务
     */
    public RuleSelectionService getSelectionService() {
        return selectionService;
    }

    /**
     * 注册规则元数据
     */
    public void registerMetadata(Rule rule, RuleMetadata metadata) {
        selectionService.registerMetadata(rule, metadata);
    }
}
