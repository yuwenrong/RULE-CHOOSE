package com.example.rule_choose.example;

import com.example.rule_choose.application.RuleApplicationService;
import com.example.rule_choose.application.dto.RuleCandidatesResponse;
import com.example.rule_choose.domain.comparator.RuleComparator;
import com.example.rule_choose.domain.model.RuleExecutionContext;
import com.example.rule_choose.domain.model.RuleExecutionResult;
import com.example.rule_choose.domain.model.RuleMetadata;
import com.example.rule_choose.domain.specification.BusinessConditionFilter;
import com.example.rule_choose.domain.specification.RuleFilter;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.Rule;
import org.jeasy.rules.api.Facts;
import org.jeasy.rules.core.RuleBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 规则引擎使用示例
 */
@Component
public class RuleExampleApplication implements CommandLineRunner {

    @Autowired
    private RuleApplicationService ruleApplicationService;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== EasyRules Rule Selection Example ===\n");

        // 1. 创建规则对象
        DiscountRule discountRuleObj = new DiscountRule(100.0, 0.1);
        VipPromotionRule vipRuleObj = new VipPromotionRule("GOLD", 1000);
        NewCustomerRule newCustomerRuleObj = new NewCustomerRule(0.15);

        // 2. 创建EasyRules Rule定义
        Rule discountRule = new RuleBuilder()
                .name("DiscountRule")
                .description("Apply discount based on order amount")
                .priority(2)
                .when(facts -> {
                    DiscountRule.Order order = facts.get("order");
                    RuleExecutionContext context = facts.get("context");
                    return order != null && context != null && discountRuleObj.when(order, context);
                })
                .then(facts -> {
                    DiscountRule.Order order = facts.get("order");
                    RuleExecutionContext context = facts.get("context");
                    if (order != null && context != null) {
                        discountRuleObj.then(order, context);
                    }
                })
                .build();

        Rule vipRule = new RuleBuilder()
                .name("VipPromotionRule")
                .description("Special promotion for VIP members")
                .priority(1)
                .when(facts -> {
                    DiscountRule.Order order = facts.get("order");
                    RuleExecutionContext context = facts.get("context");
                    return order != null && context != null && vipRuleObj.when(order, context);
                })
                .then(facts -> {
                    DiscountRule.Order order = facts.get("order");
                    RuleExecutionContext context = facts.get("context");
                    if (order != null && context != null) {
                        vipRuleObj.then(order, context);
                    }
                })
                .build();

        Rule newCustomerRule = new RuleBuilder()
                .name("NewCustomerRule")
                .description("First purchase discount for new customers")
                .priority(3)
                .when(facts -> {
                    DiscountRule.Order order = facts.get("order");
                    RuleExecutionContext context = facts.get("context");
                    return order != null && context != null && newCustomerRuleObj.when(order, context);
                })
                .then(facts -> {
                    DiscountRule.Order order = facts.get("order");
                    RuleExecutionContext context = facts.get("context");
                    if (order != null && context != null) {
                        newCustomerRuleObj.then(order, context);
                    }
                })
                .build();

        // 3. 注册规则元数据
        Map<Rule, RuleMetadata> metadata = new HashMap<>();
        metadata.put(discountRule, new RuleMetadata(2, 0.8, 1.0));
        metadata.put(vipRule, new RuleMetadata(1, 0.9, 2.0));
        metadata.put(newCustomerRule, new RuleMetadata(3, 0.7, 0.8));

        // 4. 创建规则集合
        Rules rules = new Rules(discountRule, vipRule, newCustomerRule);

        // 5. 测试场景1：VIP客户
        testScenario("Scenario 1: VIP Customer", rules, metadata, "GOLD", false, 200.0);

        // 6. 测试场景2：新客户
        testScenario("Scenario 2: New Customer", rules, metadata, "NORMAL", true, 150.0);

        // 7. 测试场景3：普通客户
        testScenario("Scenario 3: Regular Customer", rules, metadata, "NORMAL", false, 120.0);

        // 8. 演示自定义过滤器
        demonstrateCustomFilter(rules, metadata);
    }

    private void testScenario(String scenarioName, Rules rules,
                            Map<Rule, RuleMetadata> metadata,
                            String customerLevel, boolean isNewCustomer, double orderAmount) {

        System.out.println("--- " + scenarioName + " ---");

        // 创建订单
        DiscountRule.Order order = new DiscountRule.Order(
                "customer123", orderAmount, 0.0, orderAmount
        );

        // 创建上下文
        Map<String, Object> facts = new HashMap<>();
        facts.put("order", order);
        facts.put("customerLevel", customerLevel);
        facts.put("isNewCustomer", isNewCustomer);

        RuleExecutionContext context = new RuleExecutionContext(facts);

        // 创建自定义过滤器和比较器
        RuleFilter filter = RuleFilter.enabledRulesFilter()
                .and(BusinessConditionFilter.byNamePattern(".*Rule"));
        RuleComparator comparator = RuleComparator.comprehensive(metadata);

        // 执行规则
        RuleExecutionResult result = ruleApplicationService.executeWithCustomConfig(
                rules, context, filter, comparator, metadata
        );

        // 输出结果
        System.out.println("Selected Rule: " + result.getRuleName());
        System.out.println("Status: " + result.getStatus());
        System.out.println("Business Result: " + result.getBusinessResult());
        System.out.println("Execution Time: " + result.getExecutionTime() + "ms");
        System.out.println("Order Amount: $" + order.getAmount());
        System.out.println("Discount: $" + order.getDiscount());
        System.out.println("Final Amount: $" + order.getFinalAmount());
        System.out.println();
    }

    private void demonstrateCustomFilter(Rules rules,
                                      Map<Rule, RuleMetadata> metadata) {
        System.out.println("--- Demonstrating Custom Filter and Sorting ---");

        // 创建上下文
        DiscountRule.Order order = new DiscountRule.Order("customer456", 200.0, 0.0, 200.0);
        Map<String, Object> facts = new HashMap<>();
        facts.put("order", order);
        facts.put("customerLevel", "GOLD");
        facts.put("isNewCustomer", false);

        RuleExecutionContext context = new RuleExecutionContext(facts);

        // 获取候选规则
        List<Rule> candidates = ruleApplicationService.getCandidates(
                rules, context
        );

        System.out.println("Total Rules: " + rules.size());
        System.out.println("Filtered Candidates: " + candidates.size());

        // 获取排序后的候选规则
        List<Rule> sortedCandidates =
                ruleApplicationService.getSortedCandidates(rules, context);

        System.out.println("\nSorted Candidates (by priority > matchScore > weight):");
        for (int i = 0; i < sortedCandidates.size(); i++) {
            Rule rule = sortedCandidates.get(i);
            RuleMetadata meta = metadata.get(rule);
            System.out.printf("%d. %s (Priority: %d, Match: %.2f, Weight: %.2f)\n",
                    i + 1,
                    rule.getName(),
                    meta != null ? meta.getPriority() : 999,
                    meta != null ? meta.getMatchScore() : 0.0,
                    meta != null ? meta.getBusinessWeight() : 0.0);
        }

        // 获取最优规则
        ruleApplicationService.getBestRule(rules, context)
                .ifPresent(rule -> System.out.println("\nBest Rule: " + rule.getName()));

        System.out.println();
    }
}
