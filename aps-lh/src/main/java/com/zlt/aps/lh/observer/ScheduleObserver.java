package com.zlt.aps.lh.observer;

import com.zlt.aps.lh.engine.context.ScheduleResult;

/**
 * 排程观察者接口
 * 观察者模式：用于监听排程结果并执行相应操作
 *
 * 使用场景：
 * - 排程结果下发MES通知
 * - 排程日志记录
 * - 排程统计等
 */
public interface ScheduleObserver {

    /**
     * 排程完成时触发
     *
     * @param result 排程结果
     */
    void onScheduleComplete(ScheduleResult result);

    /**
     * 排程失败时触发
     *
     * @param errorMessage 错误信息
     */
    void onScheduleFailed(String errorMessage);

    /**
     * 获取观察者名称
     *
     * @return 观察者名称
     */
    String getObserverName();

    /**
     * 获取观察者优先级（数值越小优先级越高）
     *
     * @return 优先级
     */
    default int getPriority() {
        return 100;
    }
}