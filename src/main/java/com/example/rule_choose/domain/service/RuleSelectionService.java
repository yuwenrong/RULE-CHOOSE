package com.example.rule_choose.domain.service;

import com.example.rule_choose.domain.comparator.RuleComparator;
import com.example.rule_choose.domain.model.RuleExecutionContext;
import com.example.rule_choose.domain.model.RuleMetadata;
import com.example.rule_choose.domain.specification.RuleFilter;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 规则选择服务
 * 职责：
 * 1. 规则过滤：筛选出符合业务条件的候选规则
 * 2. 多维度排序：按优先级、匹配度、业务权重、执行耗时排序
 * 3. 选最优规则：取第一个（最优）规则
 */
public class RuleSelectionService {
    private final RuleFilter ruleFilter;
    private final RuleComparator ruleComparator;
    private final Map<Rule, RuleMetadata> metadataMap;

    public RuleSelectionService(RuleFilter ruleFilter, RuleComparator ruleComparator) {
        this.ruleFilter = ruleFilter;
        this.ruleComparator = ruleComparator;
        this.metadataMap = new HashMap<>();
    }

    public RuleSelectionService(RuleFilter ruleFilter, RuleComparator ruleComparator,
                                Map<Rule, RuleMetadata> metadataMap) {
        this.ruleFilter = ruleFilter;
        this.ruleComparator = ruleComparator;
        this.metadataMap = metadataMap != null ? metadataMap : new HashMap<>();
    }

    /**
     * 注册规则元数据
     */
    public void registerMetadata(Rule rule, RuleMetadata metadata) {
        metadataMap.put(rule, metadata);
    }

    /**
     * 批量注册规则元数据
     */
    public void registerMetadataAll(Map<Rule, RuleMetadata> metadata) {
        metadataMap.putAll(metadata);
    }

    /**
     * 选择最优规则
     * @param rules 所有规则
     * @param context 执行上下文
     * @return 最优规则
     */
    public Optional<Rule> selectBestRule(Rules rules, RuleExecutionContext context) {
        List<Rule> allRules = new ArrayList<>();
        rules.forEach(allRules::add);
        return selectBestRule(allRules, context);
    }

    /**
     * 选择最优规则
     * @param rules 所有规则列表
     * @param context 执行上下文
     * @return 最优规则
     */
    public Optional<Rule> selectBestRule(List<Rule> rules, RuleExecutionContext context) {
        // 1. 规则过滤
        List<Rule> filteredRules = ruleFilter.filter(rules, context);

        if (filteredRules.isEmpty()) {
            return Optional.empty();
        }

        // 2. 多维度排序
        filteredRules.sort(ruleComparator);

        // 3. 返回第一个（最优）规则
        return Optional.ofNullable(filteredRules.get(0));
    }

    /**
     * 选择最优规则并构建单规则集合
     * @param rules 所有规则
     * @param context 执行上下文
     * @return 包含最优规则的单规则集合
     */
    public Optional<Rules> selectBestRuleAsRules(Rules rules, RuleExecutionContext context) {
        return selectBestRule(rules, context)
                .map(rule -> new Rules(rule));
    }

    /**
     * 获取候选规则列表（过滤后但未排序）
     */
    public List<Rule> getCandidateRules(Rules rules, RuleExecutionContext context) {
        List<Rule> allRules = new ArrayList<>();
        rules.forEach(allRules::add);
        return ruleFilter.filter(allRules, context);
    }

    /**
     * 获取排序后的候选规则列表
     */
    public List<Rule> getSortedCandidateRules(Rules rules, RuleExecutionContext context) {
        List<Rule> candidates = getCandidateRules(rules, context);
        candidates.sort(ruleComparator);
        return candidates;
    }
}
