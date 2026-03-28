package com.zlt.aps.lh.factory;

import com.zlt.aps.lh.strategy.scheduling.SchedulingStrategy;
import com.zlt.aps.lh.strategy.machine.MachineMatchStrategy;
import com.zlt.aps.lh.strategy.priority.SkuPriorityStrategy;
import com.zlt.aps.lh.strategy.balance.FirstCheckBalanceStrategy;
import com.zlt.aps.lh.strategy.balance.MouldChangeBalanceStrategy;
import com.zlt.aps.lh.strategy.capacity.CapacityCalcStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 策略工厂类
 * 工厂模式：统一管理策略对象的创建和获取
 *
 * 支持的策略类型：
 * - 排产策略：CONTINUE-续作规格排产，NEW-新增规格排产
 * - 机台匹配策略：DEFAULT-默认机台匹配
 * - 优先级策略：DEFAULT-默认优先级排序
 * - 首检均衡策略：DEFAULT-默认首检均衡
 * - 换模均衡策略：DEFAULT-默认换模均衡
 * - 产能计算策略：DEFAULT-默认产能计算
 */
@Component
public class StrategyFactory {

    @Autowired(required = false)
    private List<SchedulingStrategy> schedulingStrategies;

    @Autowired(required = false)
    private List<MachineMatchStrategy> machineMatchStrategies;

    @Autowired(required = false)
    private List<SkuPriorityStrategy> skuPriorityStrategies;

    @Autowired(required = false)
    private List<FirstCheckBalanceStrategy> firstCheckBalanceStrategies;

    @Autowired(required = false)
    private List<MouldChangeBalanceStrategy> mouldChangeBalanceStrategies;

    @Autowired(required = false)
    private List<CapacityCalcStrategy> capacityCalcStrategies;

    /**
     * 排产策略缓存
     */
    private final Map<String, SchedulingStrategy> schedulingStrategyMap = new HashMap<>();

    /**
     * 机台匹配策略缓存
     */
    private final Map<String, MachineMatchStrategy> machineMatchStrategyMap = new HashMap<>();

    /**
     * 优先级策略缓存
     */
    private final Map<String, SkuPriorityStrategy> skuPriorityStrategyMap = new HashMap<>();

    /**
     * 首检均衡策略缓存
     */
    private final Map<String, FirstCheckBalanceStrategy> firstCheckBalanceStrategyMap = new HashMap<>();

    /**
     * 换模均衡策略缓存
     */
    private final Map<String, MouldChangeBalanceStrategy> mouldChangeBalanceStrategyMap = new HashMap<>();

    /**
     * 产能计算策略缓存
     */
    private final Map<String, CapacityCalcStrategy> capacityCalcStrategyMap = new HashMap<>();

    /**
     * 初始化策略缓存
     */
    @PostConstruct
    public void init() {
        // 初始化排产策略
        if (schedulingStrategies != null) {
            for (SchedulingStrategy strategy : schedulingStrategies) {
                schedulingStrategyMap.put(strategy.getStrategyType(), strategy);
            }
        }

        // 初始化机台匹配策略
        if (machineMatchStrategies != null) {
            for (MachineMatchStrategy strategy : machineMatchStrategies) {
                machineMatchStrategyMap.put(strategy.getStrategyType(), strategy);
            }
        }

        // 初始化优先级策略
        if (skuPriorityStrategies != null) {
            for (SkuPriorityStrategy strategy : skuPriorityStrategies) {
                skuPriorityStrategyMap.put(strategy.getStrategyType(), strategy);
            }
        }

        // 初始化首检均衡策略
        if (firstCheckBalanceStrategies != null) {
            for (FirstCheckBalanceStrategy strategy : firstCheckBalanceStrategies) {
                firstCheckBalanceStrategyMap.put(strategy.getStrategyType(), strategy);
            }
        }

        // 初始化换模均衡策略
        if (mouldChangeBalanceStrategies != null) {
            for (MouldChangeBalanceStrategy strategy : mouldChangeBalanceStrategies) {
                mouldChangeBalanceStrategyMap.put(strategy.getStrategyType(), strategy);
            }
        }

        // 初始化产能计算策略
        if (capacityCalcStrategies != null) {
            for (CapacityCalcStrategy strategy : capacityCalcStrategies) {
                capacityCalcStrategyMap.put(strategy.getStrategyType(), strategy);
            }
        }
    }

    /**
     * 获取排产策略
     *
     * @param strategyType 策略类型
     * @return 排产策略
     */
    public SchedulingStrategy getSchedulingStrategy(String strategyType) {
        SchedulingStrategy strategy = schedulingStrategyMap.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown scheduling strategy type: " + strategyType);
        }
        return strategy;
    }

    /**
     * 获取排产策略（带默认值）
     *
     * @param strategyType 策略类型
     * @param defaultType 默认策略类型
     * @return 排产策略
     */
    public SchedulingStrategy getSchedulingStrategy(String strategyType, String defaultType) {
        SchedulingStrategy strategy = schedulingStrategyMap.get(strategyType);
        return strategy != null ? strategy : schedulingStrategyMap.get(defaultType);
    }

    /**
     * 获取机台匹配策略
     *
     * @param strategyType 策略类型
     * @return 机台匹配策略
     */
    public MachineMatchStrategy getMachineMatchStrategy(String strategyType) {
        MachineMatchStrategy strategy = machineMatchStrategyMap.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown machine match strategy type: " + strategyType);
        }
        return strategy;
    }

    /**
     * 获取优先级策略
     *
     * @param strategyType 策略类型
     * @return 优先级策略
     */
    public SkuPriorityStrategy getSkuPriorityStrategy(String strategyType) {
        SkuPriorityStrategy strategy = skuPriorityStrategyMap.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown priority strategy type: " + strategyType);
        }
        return strategy;
    }

    /**
     * 获取首检均衡策略
     *
     * @param strategyType 策略类型
     * @return 首检均衡策略
     */
    public FirstCheckBalanceStrategy getFirstCheckBalanceStrategy(String strategyType) {
        FirstCheckBalanceStrategy strategy = firstCheckBalanceStrategyMap.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown first check balance strategy type: " + strategyType);
        }
        return strategy;
    }

    /**
     * 获取换模均衡策略
     *
     * @param strategyType 策略类型
     * @return 换模均衡策略
     */
    public MouldChangeBalanceStrategy getMouldChangeBalanceStrategy(String strategyType) {
        MouldChangeBalanceStrategy strategy = mouldChangeBalanceStrategyMap.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown mould change balance strategy type: " + strategyType);
        }
        return strategy;
    }

    /**
     * 获取产能计算策略
     *
     * @param strategyType 策略类型
     * @return 产能计算策略
     */
    public CapacityCalcStrategy getCapacityCalcStrategy(String strategyType) {
        CapacityCalcStrategy strategy = capacityCalcStrategyMap.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown capacity calc strategy type: " + strategyType);
        }
        return strategy;
    }

    /**
     * 获取默认排产策略（续作）
     *
     * @return 排产策略
     */
    public SchedulingStrategy getContinueSchedulingStrategy() {
        return getSchedulingStrategy("CONTINUE", "CONTINUE");
    }

    /**
     * 获取默认排产策略（新增）
     *
     * @return 排产策略
     */
    public SchedulingStrategy getNewSchedulingStrategy() {
        return getSchedulingStrategy("NEW", "NEW");
    }

    /**
     * 获取默认机台匹配策略
     *
     * @return 机台匹配策略
     */
    public MachineMatchStrategy getDefaultMachineMatchStrategy() {
        return getMachineMatchStrategy("DEFAULT", "DEFAULT");
    }

    /**
     * 获取默认优先级策略
     *
     * @return 优先级策略
     */
    public SkuPriorityStrategy getDefaultPriorityStrategy() {
        return getSkuPriorityStrategy("DEFAULT", "DEFAULT");
    }

    /**
     * 获取默认首检均衡策略
     *
     * @return 首检均衡策略
     */
    public FirstCheckBalanceStrategy getDefaultFirstCheckBalanceStrategy() {
        return getFirstCheckBalanceStrategy("DEFAULT", "DEFAULT");
    }

    /**
     * 获取默认换模均衡策略
     *
     * @return 换模均衡策略
     */
    public MouldChangeBalanceStrategy getDefaultMouldChangeBalanceStrategy() {
        return getMouldChangeBalanceStrategy("DEFAULT", "DEFAULT");
    }

    /**
     * 获取默认产能计算策略
     *
     * @return 产能计算策略
     */
    public CapacityCalcStrategy getDefaultCapacityCalcStrategy() {
        return getCapacityCalcStrategy("DEFAULT", "DEFAULT");
    }

    /**
     * 注册排产策略（供测试或扩展使用）
     *
     * @param strategyType 策略类型
     * @param strategy 策略实例
     */
    public void registerSchedulingStrategy(String strategyType, SchedulingStrategy strategy) {
        schedulingStrategyMap.put(strategyType, strategy);
    }

    /**
     * 注册机台匹配策略
     *
     * @param strategyType 策略类型
     * @param strategy 策略实例
     */
    public void registerMachineMatchStrategy(String strategyType, MachineMatchStrategy strategy) {
        machineMatchStrategyMap.put(strategyType, strategy);
    }
}