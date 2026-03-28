package com.zlt.aps.lh.observer.impl;

import com.zlt.aps.lh.engine.context.ScheduleResult;
import com.zlt.aps.lh.observer.ScheduleObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * MES通知观察者
 * 观察者模式实现：将排程结果下发到MES系统
 */
@Component
public class MesNotificationObserver implements ScheduleObserver {

    private static final Logger logger = LoggerFactory.getLogger(MesNotificationObserver.class);

    /**
     * MES系统是否可用
     */
    private boolean mesAvailable = true;

    @Override
    public void onScheduleComplete(ScheduleResult result) {
        if (!result.isSuccess()) {
            logger.info("排程未成功，跳过MES通知");
            return;
        }

        if (!mesAvailable) {
            logger.warn("MES系统不可用，无法下发排程结果");
            return;
        }

        try {
            // 构建MES消息
            buildAndSendMesMessage(result);
            logger.info("排程结果已下发MES，批次号：{}", result.getBatchNo());
        } catch (Exception e) {
            logger.error("MES通知失败", e);
            throw new RuntimeException("MES通知失败: " + e.getMessage(), e);
        }
    }

    @Override
    public void onScheduleFailed(String errorMessage) {
        logger.warn("排程失败，发送告警通知，错误信息：{}", errorMessage);
        // 这里可以发送告警通知到相关人员
        sendAlertNotification(errorMessage);
    }

    @Override
    public String getObserverName() {
        return "MES通知观察者";
    }

    @Override
    public int getPriority() {
        return 10; // 高优先级
    }

    /**
     * 构建并发送MES消息
     *
     * @param result 排程结果
     */
    private void buildAndSendMesMessage(ScheduleResult result) {
        // TODO: 实现MES消息构建和发送逻辑
        // 1. 将排程结果转换为MES格式
        // 2. 调用MES接口下发
        // 3. 处理返回结果

        logger.debug("构建MES消息，条数：{}", result.getScheduleResultItems().size());
    }

    /**
     * 发送告警通知
     *
     * @param errorMessage 错误信息
     */
    private void sendAlertNotification(String errorMessage) {
        // TODO: 实现告警通知逻辑
        logger.warn("发送告警：{}", errorMessage);
    }

    /**
     * 设置MES系统可用性
     *
     * @param available 是否可用
     */
    public void setMesAvailable(boolean available) {
        this.mesAvailable = available;
    }
}