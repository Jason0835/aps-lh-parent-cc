package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.MpMonthPlanProdFinal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 月生产计划Mapper接口
 * 表名：T_MP_MONTH_PLAN_PROD_FINAL
 */
@Mapper
public interface MpMonthPlanProdFinalMapper extends BaseMapper<MpMonthPlanProdFinal> {

    /**
     * 查询某月生产计划
     *
     * @param factoryCode  分厂编号
     * @param planMonth   计划月份
     * @return 月生产计划列表
     */
    List<MpMonthPlanProdFinal> selectByFactoryAndMonth(@Param("factoryCode") String factoryCode,
                                                        @Param("planMonth") String planMonth);

    /**
     * 根据排程日期查询待排产的计划项
     *
     * @param factoryCode  分厂编号
     * @param scheduleDate 排程日期
     * @return 待排产计划列表
     */
    List<MpMonthPlanProdFinal> selectPendingItems(@Param("factoryCode") String factoryCode,
                                                   @Param("scheduleDate") Date scheduleDate);

    /**
     * 更新已完成数量
     *
     * @param id          计划ID
     * @param completedQty 已完成数量
     * @return 影响行数
     */
    int updateCompletedQty(@Param("id") Long id, @Param("completedQty") Integer completedQty);

    /**
     * 根据物料编码查询计划项
     *
     * @param materialCode 物料编码
     * @return 计划项
     */
    MpMonthPlanProdFinal selectByMaterialCode(@Param("materialCode") String materialCode);
}