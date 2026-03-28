package com.zlt.aps.lh.observer;

import com.zlt.aps.lh.engine.context.ScheduleResult;

/**
 * 排程主题接口
 * 观察者模式：主题定义，用于管理观察者
 */
public interface ScheduleSubject {

    /**
     * 注册观察者
     *
     * @param observer 观察者
     */
    void attachObserver(ScheduleObserver observer);

    /**
     * 移除观察者
     *
     * @param observer 观察者
     */
    void detachObserver(ScheduleObserver observer);

    /**
     * 通知所有观察者排程完成
     *
     * @param result 排程结果
     */
    void notifyObservers(ScheduleResult result);
}