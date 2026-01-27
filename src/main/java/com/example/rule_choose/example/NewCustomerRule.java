package com.example.rule_choose.example;

import com.example.rule_choose.domain.model.RuleExecutionContext;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 示例规则：新客户优惠规则
 */
@Data
@AllArgsConstructor
public class NewCustomerRule {
    private double firstPurchaseDiscount;

    public boolean when(DiscountRule.Order order, RuleExecutionContext context) {
        Boolean isNewCustomer = (Boolean) context.getFact("isNewCustomer");
        return Boolean.TRUE.equals(isNewCustomer);
    }

    public void then(DiscountRule.Order order, RuleExecutionContext context) {
        double discount = order.getAmount() * firstPurchaseDiscount;
        order.setDiscount(order.getDiscount() + discount);
        order.setFinalAmount(order.getAmount() - order.getDiscount());

        context.setBusinessResult(String.format(
                "New customer discount: %.0f%% off",
                firstPurchaseDiscount * 100
        ));
    }
}
