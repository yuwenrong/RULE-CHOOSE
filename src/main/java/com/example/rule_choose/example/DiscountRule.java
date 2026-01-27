package com.example.rule_choose.example;

import com.example.rule_choose.domain.model.RuleExecutionContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.jeasy.rules.annotation.*;

/**
 * 示例规则：折扣规则
 */
@Data
@AllArgsConstructor
public class DiscountRule {
    private double minAmount;
    private double discountRate;

    @Condition
    public boolean when(@Fact("order") Order order, @Fact("context") RuleExecutionContext context) {
        return order.getAmount() >= minAmount;
    }

    @Action
    public void then(@Fact("order") Order order, @Fact("context") RuleExecutionContext context) {
        double discount = order.getAmount() * discountRate;
        order.setDiscount(discount);
        order.setFinalAmount(order.getAmount() - discount);

        context.setBusinessResult(String.format(
                "Applied %.0f%% discount: $%.2f saved",
                discountRate * 100,
                discount
        ));
    }

    @Data
    @AllArgsConstructor
    public static class Order {
        private String customerId;
        private double amount;
        private double discount;
        private double finalAmount;
    }
}
