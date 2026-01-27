package com.example.rule_choose.application;

import com.example.rule_choose.domain.comparator.RuleComparator;
import com.example.rule_choose.domain.model.RuleExecutionContext;
import com.example.rule_choose.domain.model.RuleExecutionResult;
import com.example.rule_choose.domain.model.RuleMetadata;
import com.example.rule_choose.domain.service.RuleExecutionFacade;
import com.example.rule_choose.domain.service.RuleSelectionService;
import com.example.rule_choose.domain.specification.RuleFilter;
import org.jeasy.rules.api.Rules;
import org.jeasy.rules.api.Rule;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 规则应用服务
 * 应用层负责编排领域服务，对外提供统一的业务接口
 */
@Service
public class RuleApplicationService {
    private final RuleExecutionFacade executionFacade;

    public RuleApplicationService() {
        // 默认配置：使用综合排序策略
        RuleComparator comparator = RuleComparator.comprehensive(Map.of());
        RuleFilter filter = RuleFilter.enabledRulesFilter();
        this.executionFacade = new RuleExecutionFacade(filter, comparator);
    }

    /**
     * 执行规则并返回结果
     * @param rules 规则集合
     * @param context 执行上下文
     * @return 执行结果
     */
    public RuleExecutionResult execute(Rules rules, RuleExecutionContext context) {
        return executionFacade.executeBestRule(rules, context);
    }

    /**
     * 执行规则（使用自定义过滤器和比较器）
     */
    public RuleExecutionResult executeWithCustomConfig(
            Rules rules,
            RuleExecutionContext context,
            RuleFilter filter,
            RuleComparator comparator,
            Map<org.jeasy.rules.api.Rule, RuleMetadata> metadataMap) {

        RuleExecutionFacade customFacade = new RuleExecutionFacade(filter, comparator, metadataMap);
        return customFacade.executeBestRule(rules, context);
    }

    /**
     * 获取候选规则列表
     */
    public List<org.jeasy.rules.api.Rule> getCandidates(Rules rules, RuleExecutionContext context) {
        return executionFacade.getSelectionService().getCandidateRules(rules, context);
    }

    /**
     * 获取排序后的候选规则列表
     */
    public List<org.jeasy.rules.api.Rule> getSortedCandidates(Rules rules, RuleExecutionContext context) {
        return executionFacade.getSelectionService().getSortedCandidateRules(rules, context);
    }

    /**
     * 获取最优规则
     */
    public Optional<org.jeasy.rules.api.Rule> getBestRule(Rules rules, RuleExecutionContext context) {
        return executionFacade.getSelectionService().selectBestRule(rules, context);
    }
}
