# Rule-Choose - 基于EasyRules的规则选择引擎

基于EasyRules和DDD设计思想实现的规则选择和执行系统，支持规则过滤、多维度排序、最优规则选择和执行。

## 项目特性

- ✅ **规则过滤**：复用RuleFilter接口，筛选出符合业务条件的候选规则
- ✅ **多维度排序**：自定义RuleComparator，支持按优先级、匹配度、业务权重、执行耗时等多条件排序
- ✅ **选最优规则**：从排序后的候选规则中取第一个（最优），构建单规则Rules集合
- ✅ **执行最优规则**：用原生DefaultRulesEngine执行该单规则，保证执行逻辑兼容
- ✅ **结果封装**：统一返回规则执行结果（规则名称、执行状态、业务结果）
- 🎯 **DDD架构**：清晰的领域分层设计
- 🔄 **可扩展**：过滤器和比较器可组合使用
- 📦 **可复用**：组件解耦，支持独立使用

## 技术栈

- **Java**: 11
- **Spring Boot**: 2.7.18
- **EasyRules**: 4.1.0
- **Lombok**: Latest
- **Maven**: 3.x

## 快速开始

### 1. 编译项目

```bash
mvn clean compile
```

### 2. 运行项目

```bash
mvn spring-boot:run
```

### 3. 运行测试

```bash
mvn test
```

## 项目结构

```
rule-choose/
├── src/
│   ├── main/
│   │   ├── java/com/example/rule_choose/
│   │   │   ├── domain/                    # 领域层
│   │   │   │   ├── model/                # 领域模型
│   │   │   │   │   ├── RuleExecutionContext.java      # 规则执行上下文
│   │   │   │   │   ├── RuleExecutionResult.java        # 规则执行结果
│   │   │   │   │   ├── RuleMetadata.java              # 规则元数据
│   │   │   │   │   └── ExecutionStatus.java            # 执行状态枚举
│   │   │   │   ├── specification/        # 领域规约（过滤器）
│   │   │   │   │   ├── RuleFilter.java               # 规则过滤器接口
│   │   │   │   │   └── BusinessConditionFilter.java  # 业务条件过滤器
│   │   │   │   ├── comparator/           # 领域比较器
│   │   │   │   │   └── RuleComparator.java            # 规则比较器
│   │   │   │   └── service/              # 领域服务
│   │   │   │       ├── RuleSelectionService.java     # 规则选择服务
│   │   │   │       └── RuleExecutionFacade.java     # 规则执行门面
│   │   │   ├── application/             # 应用层
│   │   │   │   ├── RuleApplicationService.java      # 应用服务
│   │   │   │   └── dto/                                  # 数据传输对象
│   │   │   ├── example/               # 示例代码
│   │   │   │   ├── DiscountRule.java               # 折扣规则
│   │   │   │   ├── VipPromotionRule.java           # VIP促销规则
│   │   │   │   ├── NewCustomerRule.java            # 新客户规则
│   │   │   │   └── RuleExampleApplication.java     # 规则示例应用
│   │   │   └── RuleChooseApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/rule_choose/
│           └── RuleSelectionServiceTest.java    # 规则选择服务测试
└── pom.xml
```

## 核心概念

### 1. 规则过滤器 (RuleFilter)

用于筛选符合条件的规则：

```java
// 默认过滤器：筛选所有启用的规则
RuleFilter filter = RuleFilter.enabledRulesFilter();

// 自定义过滤器：按名称模式
RuleFilter nameFilter = BusinessConditionFilter.byNamePattern(".*Rule");

// 组合过滤器
RuleFilter combinedFilter = filter.and(nameFilter);
```

### 2. 规则比较器 (RuleComparator)

支持多种排序策略：

```java
Map<Rule, RuleMetadata> metadata = new HashMap<>();

// 综合排序（优先级 > 匹配度 > 业务权重 > 执行耗时）
RuleComparator comprehensiveComparator = RuleComparator.comprehensive(metadata);

// 单一维度排序
RuleComparator priorityComparator = new RuleComparator(
    metadata, 
    RuleComparator.SortStrategy.PRIORITY
);
```

### 3. 规则选择服务 (RuleSelectionService)

```java
RuleSelectionService service = new RuleSelectionService(
    filter, 
    comparator, 
    metadata
);

// 选择最优规则
Optional<Rule> bestRule = service.selectBestRule(rules, context);

// 获取候选规则列表
List<Rule> candidates = service.getCandidateRules(rules, context);
```

### 4. 规则执行门面 (RuleExecutionFacade)

```java
RuleExecutionFacade facade = new RuleExecutionFacade(filter, comparator);

// 执行最优规则
RuleExecutionResult result = facade.executeBestRule(rules, context);
```

## 使用示例

### 基础示例

```java
// 1. 创建规则
Rule discountRule = new RuleBuilder()
    .name("DiscountRule")
    .description("Apply discount based on order amount")
    .priority(2)
    .when(facts -> {
        Order order = facts.get("order");
        return order.getAmount() >= 100;
    })
    .then(facts -> {
        Order order = facts.get("order");
        order.setDiscount(order.getAmount() * 0.1);
    })
    .build();

// 2. 注册元数据
Map<Rule, RuleMetadata> metadata = new HashMap<>();
metadata.put(discountRule, new RuleMetadata(2, 0.9, 1.5));

// 3. 创建规则集合
Rules rules = new Rules(discountRule);

// 4. 创建执行上下文
Map<String, Object> facts = new HashMap<>();
facts.put("order", new Order("customer1", 200.0));
RuleExecutionContext context = new RuleExecutionContext(facts);

// 5. 执行规则
RuleApplicationService service = new RuleApplicationService();
RuleExecutionResult result = service.execute(rules, context);

System.out.println("执行规则: " + result.getRuleName());
System.out.println("执行状态: " + result.getStatus());
System.out.println("业务结果: " + result.getBusinessResult());
```

### 自定义过滤器

```java
// 基于业务数据的自定义过滤器
RuleFilter businessFilter = (rules, context) -> {
    Double orderAmount = (Double) context.getFact("orderAmount");
    return rules.stream()
        .filter(rule -> {
            // 自定义过滤逻辑
            return rule.getPriority() < 10;
        })
        .collect(Collectors.toList());
};

// 组合使用
RuleFilter combinedFilter = RuleFilter.enabledRulesFilter()
    .and(businessFilter);
```

### 自定义排序

```java
// 创建自定义元数据
RuleMetadata metadata = new RuleMetadata();
metadata.setPriority(1);
metadata.setMatchScore(0.95);
metadata.setBusinessWeight(2.0);
metadata.setExecutionTime(50);

// 使用综合排序
RuleComparator comparator = RuleComparator.comprehensive(metadataMap);
```

## 架构设计

### DDD分层架构

1. **领域层 (Domain Layer)**
   - 封装核心业务逻辑
   - 定义领域模型和服务
   - 保持独立性和可测试性

2. **应用层 (Application Layer)**
   - 编排领域服务
   - 提供统一的业务接口
   - 处理DTO转换

3. **基础设施层 (Infrastructure Layer)**
   - EasyRules引擎集成
   - 规则执行和存储

### 核心流程

```
1. 规则输入 → 2. 规则过滤 → 3. 多维度排序 → 4. 选最优规则 → 5. 执行规则 → 6. 结果封装
   ↓              ↓              ↓               ↓             ↓            ↓
Rules集      候选规则      排序后规则      最优规则      执行结果    统一结果
```

## 排序策略

系统支持以下排序策略：

| 策略 | 说明 | 排序方向 |
|------|------|----------|
| PRIORITY | 按优先级 | 数值越小越优先 |
| MATCH_SCORE | 按匹配度 | 数值越大越优先 |
| BUSINESS_WEIGHT | 按业务权重 | 数值越大越优先 |
| EXECUTION_TIME | 按执行耗时 | 数值越小越优先 |
| COMPREHENSIVE | 综合排序 | 优先级 > 匹配度 > 权重 > 耗时 |

## 扩展指南

### 添加自定义过滤器

```java
public class CustomRuleFilter implements RuleFilter {
    @Override
    public List<Rule> filter(List<Rule> rules, RuleExecutionContext context) {
        // 自定义过滤逻辑
        return rules.stream()
            .filter(rule -> /* 你的条件 */)
            .collect(Collectors.toList());
    }
}
```

### 添加自定义比较器

```java
public class CustomRuleComparator implements Comparator<Rule> {
    @Override
    public int compare(Rule r1, Rule r2) {
        // 自定义比较逻辑
        return Integer.compare(r1.getPriority(), r2.getPriority());
    }
}
```

## 测试

项目包含完整的单元测试：

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=RuleSelectionServiceTest
```

## 运行示例

项目内置了完整的示例代码，启动后会自动运行三个场景：

1. **VIP客户场景**：测试VIP客户优惠规则
2. **新客户场景**：测试新客户首次购买优惠
3. **普通客户场景**：测试普通客户折扣规则

输出示例：

```
=== EasyRules Rule Selection Example ===

--- Scenario 1: VIP Customer ---
Selected Rule: VipPromotionRule
Status: SUCCESS
Execution Time: 2ms

--- Demonstrating Custom Filter and Sorting ---
Total Rules: 3
Filtered Candidates: 3

Sorted Candidates (by priority > matchScore > weight):
1. VipPromotionRule (Priority: 1, Match: 0.90, Weight: 2.00)
2. DiscountRule (Priority: 2, Match: 0.80, Weight: 1.00)
3. NewCustomerRule (Priority: 3, Match: 0.70, Weight: 0.80)

Best Rule: VipPromotionRule
```

## 常见问题

**Q: 如何添加新规则？**

A: 继承或实现Rule接口，使用RuleBuilder构建规则：

```java
Rule newRule = new RuleBuilder()
    .name("MyRule")
    .when(facts -> true)
    .then(facts -> {})
    .build();
```

**Q: 如何自定义排序规则？**

A: 创建RuleComparator并指定SortStrategy，或实现自定义Comparator。

**Q: 如何组合多个过滤器？**

A: 使用RuleFilter的and()或or()方法组合过滤器：

```java
RuleFilter combined = filter1.and(filter2);
```

## 许可证

本项目仅用于学习和演示目的。

## 贡献

欢迎提交Issue和Pull Request！

## 作者

Rule-Choose Development Team
