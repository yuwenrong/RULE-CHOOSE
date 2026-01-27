package com.example.rule_choose;

import com.example.rule_choose.domain.comparator.RuleComparator;
import com.example.rule_choose.domain.model.RuleExecutionContext;
import com.example.rule_choose.domain.model.RuleMetadata;
import com.example.rule_choose.domain.service.RuleSelectionService;
import com.example.rule_choose.domain.specification.RuleFilter;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.core.RuleBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 规则选择服务测试
 */
class RuleSelectionServiceTest {

    private RuleSelectionService selectionService;
    private Map<Rule, RuleMetadata> metadataMap;
    private List<Rule> testRules;

    @BeforeEach
    void setUp() {
        // 创建测试规则
        Rule rule1 = createTestRule("Rule1", 1);
        Rule rule2 = createTestRule("Rule2", 2);
        Rule rule3 = createTestRule("Rule3", 3);

        testRules = List.of(rule1, rule2, rule3);

        // 创建元数据
        metadataMap = new HashMap<>();
        metadataMap.put(rule1, new RuleMetadata(1, 0.9, 1.0));
        metadataMap.put(rule2, new RuleMetadata(2, 0.8, 2.0));
        metadataMap.put(rule3, new RuleMetadata(3, 0.7, 0.5));

        // 创建服务
        RuleFilter filter = RuleFilter.enabledRulesFilter();
        RuleComparator comparator = RuleComparator.comprehensive(metadataMap);
        selectionService = new RuleSelectionService(filter, comparator, metadataMap);
    }

    @Test
    void testSelectBestRule_ReturnsHighestPriority() {
        RuleExecutionContext context = new RuleExecutionContext(new HashMap<>());

        Optional<Rule> bestRule = selectionService.selectBestRule(testRules, context);

        assertTrue(bestRule.isPresent());
        assertEquals("Rule1", bestRule.get().getName());
    }

    @Test
    void testSelectBestRule_WithFilter() {
        // 创建自定义过滤器，只返回 Rule2 和 Rule3
        RuleFilter customFilter = (rules, ctx) -> rules.stream()
                .filter(r -> !r.getName().equals("Rule1"))
                .collect(java.util.stream.Collectors.toList());

        RuleFilter combinedFilter = RuleFilter.enabledRulesFilter().and(customFilter);
        RuleComparator comparator = RuleComparator.comprehensive(metadataMap);
        selectionService = new RuleSelectionService(combinedFilter, comparator, metadataMap);

        RuleExecutionContext context = new RuleExecutionContext(new HashMap<>());

        Optional<Rule> bestRule = selectionService.selectBestRule(testRules, context);

        assertTrue(bestRule.isPresent());
        assertEquals("Rule2", bestRule.get().getName());
    }

    @Test
    void testSelectBestRule_NoMatchingRules() {
        RuleFilter emptyFilter = (rules, ctx) -> List.of();
        RuleComparator comparator = RuleComparator.comprehensive(metadataMap);
        selectionService = new RuleSelectionService(emptyFilter, comparator, metadataMap);

        RuleExecutionContext context = new RuleExecutionContext(new HashMap<>());

        Optional<Rule> bestRule = selectionService.selectBestRule(testRules, context);

        assertFalse(bestRule.isPresent());
    }

    @Test
    void testGetSortedCandidateRules() {
        RuleExecutionContext context = new RuleExecutionContext(new HashMap<>());

        List<Rule> sortedRules = selectionService.getSortedCandidateRules(
                new Rules(testRules), context
        );

        assertEquals(3, sortedRules.size());
        assertEquals("Rule1", sortedRules.get(0).getName());
        assertEquals("Rule2", sortedRules.get(1).getName());
        assertEquals("Rule3", sortedRules.get(2).getName());
    }

    @Test
    void testDifferentSortStrategies() {
        RuleExecutionContext context = new RuleExecutionContext(new HashMap<>());

        // 按匹配度排序
        RuleComparator matchComparator = new RuleComparator(
                metadataMap,
                RuleComparator.SortStrategy.MATCH_SCORE
        );

        // 测试匹配度排序
        selectionService = new RuleSelectionService(
                RuleFilter.enabledRulesFilter(), matchComparator, metadataMap
        );
        List<Rule> byMatchScore = selectionService.getSortedCandidateRules(
                new Rules(testRules), context
        );

        assertEquals("Rule1", byMatchScore.get(0).getName());
    }

    private Rule createTestRule(String name, int priority) {
        return new RuleBuilder()
                .name(name)
                .description("Test rule " + name)
                .priority(priority)
                .when(facts -> true)
                .then(facts -> {})
                .build();
    }
}
