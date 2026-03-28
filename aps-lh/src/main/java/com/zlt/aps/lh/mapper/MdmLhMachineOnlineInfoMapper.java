package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.MdmLhMachineOnlineInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 硫化机台在机信息Mapper接口
 * 表名：T_MDM_LH_MACHINE_ONLINE_INFO
 */
@Mapper
public interface MdmLhMachineOnlineInfoMapper extends BaseMapper<MdmLhMachineOnlineInfo> {

    /**
     * 查询某日在机信息列表
     *
     * @param factoryCode 分厂编号
     * @param onlineDate  在机日期
     * @return 在机信息列表
     */
    List<MdmLhMachineOnlineInfo> selectByOnlineDate(@Param("factoryCode") String factoryCode,
                                                      @Param("onlineDate") Date onlineDate);

    /**
     * 查询某机台的在机信息
     *
     * @param machineCode 机台编号
     * @param onlineDate  在机日期
     * @return 在机信息列表
     */
    List<MdmLhMachineOnlineInfo> selectByMachineCode(@Param("machineCode") String machineCode,
                                                       @Param("onlineDate") Date onlineDate);

    /**
     * 查询某日期范围内的在机信息
     *
     * @param factoryCode 分厂编号
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 在机信息列表
     */
    List<MdmLhMachineOnlineInfo> selectByDateRange(@Param("factoryCode") String factoryCode,
                                                     @Param("startDate") Date startDate,
                                                     @Param("endDate") Date endDate);

    /**
     * 查询最新在机信息（前日夜班在产规格）
     *
     * @param factoryCode 分厂编号
     * @param queryDate   查询日期
     * @return 在机信息列表
     */
    List<MdmLhMachineOnlineInfo> selectLatestOnlineInfo(@Param("factoryCode") String factoryCode,
                                                          @Param("queryDate") Date queryDate);
}