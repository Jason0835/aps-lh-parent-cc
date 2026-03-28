package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.MdmWorkCalendar;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 工作日历Mapper接口
 * 表名：T_MDM_WORK_CALENDAR
 */
@Mapper
public interface MdmWorkCalendarMapper extends BaseMapper<MdmWorkCalendar> {

    /**
     * 查询某日期的工作日历
     *
     * @param factoryCode 分厂编号
     * @param workDate    工作日期
     * @return 工作日历列表
     */
    List<MdmWorkCalendar> selectByDate(@Param("factoryCode") String factoryCode,
                                        @Param("workDate") Date workDate);

    /**
     * 查询日期范围内的工作日历
     *
     * @param factoryCode 分厂编号
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 工作日历列表
     */
    List<MdmWorkCalendar> selectByDateRange(@Param("factoryCode") String factoryCode,
                                              @Param("startDate") Date startDate,
                                              @Param("endDate") Date endDate);

    /**
     * 查询某日某班次是否开工
     *
     * @param factoryCode 分厂编号
     * @param workDate    工作日期
     * @param shiftClass  班次（1-早班，2-中班，3-夜班）
     * @return 工作日历
     */
    MdmWorkCalendar selectByDateAndShift(@Param("factoryCode") String factoryCode,
                                          @Param("workDate") Date workDate,
                                          @Param("shiftClass") Integer shiftClass);

    /**
     * 查询工作日
     *
     * @param factoryCode 分厂编号
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 工作日期列表
     */
    List<Date> selectWorkDates(@Param("factoryCode") String factoryCode,
                                @Param("startDate") Date startDate,
                                @Param("endDate") Date endDate);
}