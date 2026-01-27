package com.example.rule_choose.example;

import com.example.rule_choose.domain.model.RuleExecutionContext;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 示例规则：VIP会员促销规则
 */
@Data
@AllArgsConstructor
public class VipPromotionRule {
    private String customerLevel;
    private double bonusPoints;

    public boolean when(DiscountRule.Order order, RuleExecutionContext context) {
        return customerLevel.equals(context.getFact("customerLevel"))
                && order.getAmount() > 0;
    }

    public void then(DiscountRule.Order order, RuleExecutionContext context) {
        context.putFact("bonusPoints", bonusPoints);
        context.setBusinessResult(String.format(
                "VIP promotion: Earned %.0f bonus points",
                bonusPoints
        ));
    }
}
