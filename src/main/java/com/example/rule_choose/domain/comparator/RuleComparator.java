package com.example.rule_choose.domain.comparator;

import com.example.rule_choose.domain.model.RuleMetadata;
import org.jeasy.rules.api.Rule;

import java.util.Comparator;
import java.util.Map;

/**
 * 多维度规则比较器
 * 支持按优先级、匹配度、业务权重、执行耗时排序
 */
public class RuleComparator implements Comparator<Rule> {
    private final Map<Rule, RuleMetadata> metadataMap;
    private final SortStrategy strategy;

    public RuleComparator(Map<Rule, RuleMetadata> metadataMap, SortStrategy strategy) {
        this.metadataMap = metadataMap;
        this.strategy = strategy;
    }

    @Override
    public int compare(Rule rule1, Rule rule2) {
        RuleMetadata meta1 = metadataMap.getOrDefault(rule1, new RuleMetadata());
        RuleMetadata meta2 = metadataMap.getOrDefault(rule2, new RuleMetadata());

        return strategy.compare(meta1, meta2);
    }

    /**
     * 排序策略枚举
     */
    public enum SortStrategy {
        /**
         * 按优先级排序（数值越小越优先）
         */
        PRIORITY((m1, m2) -> Integer.compare(m1.getPriority(), m2.getPriority())),

        /**
         * 按匹配度排序（数值越大越优先）
         */
        MATCH_SCORE((m1, m2) -> Double.compare(m2.getMatchScore(), m1.getMatchScore())),

        /**
         * 按业务权重排序（数值越大越优先）
         */
        BUSINESS_WEIGHT((m1, m2) -> Double.compare(m2.getBusinessWeight(), m1.getBusinessWeight())),

        /**
         * 按执行耗时排序（数值越小越优先）
         */
        EXECUTION_TIME((m1, m2) -> Long.compare(m1.getExecutionTime(), m2.getExecutionTime())),

        /**
         * 综合排序：优先级 > 匹配度 > 业务权重 > 执行耗时
         */
        COMPREHENSIVE((m1, m2) -> {
            int priorityCompare = Integer.compare(m1.getPriority(), m2.getPriority());
            if (priorityCompare != 0) return priorityCompare;

            int matchCompare = Double.compare(m2.getMatchScore(), m1.getMatchScore());
            if (matchCompare != 0) return matchCompare;

            int weightCompare = Double.compare(m2.getBusinessWeight(), m1.getBusinessWeight());
            if (weightCompare != 0) return weightCompare;

            return Long.compare(m1.getExecutionTime(), m2.getExecutionTime());
        });

        private final java.util.function.BiFunction<RuleMetadata, RuleMetadata, Integer> comparator;

        SortStrategy(java.util.function.BiFunction<RuleMetadata, RuleMetadata, Integer> comparator) {
            this.comparator = comparator;
        }

        public int compare(RuleMetadata m1, RuleMetadata m2) {
            return comparator.apply(m1, m2);
        }
    }

    /**
     * 创建综合排序的比较器
     */
    public static RuleComparator comprehensive(Map<Rule, RuleMetadata> metadataMap) {
        return new RuleComparator(metadataMap, SortStrategy.COMPREHENSIVE);
    }
}
