package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.LhParams;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 硫化参数Mapper接口
 * 表名：T_LH_PARAMS
 */
@Mapper
public interface LhParamsMapper extends BaseMapper<LhParams> {

    /**
     * 根据参数编码查询参数值
     *
     * @param paramCode 参数编码
     * @return 参数实体
     */
    LhParams selectByParamCode(@Param("paramCode") String paramCode);

    /**
     * 根据参数编码列表批量查询参数
     *
     * @param paramCodes 参数编码列表
     * @return 参数列表
     */
    List<LhParams> selectByParamCodeList(@Param("paramCodes") List<String> paramCodes);

    /**
     * 查询所有启用的参数
     *
     * @return 参数列表
     */
    List<LhParams> selectAllEnabled();

    /**
     * 根据参数类型查询参数列表
     *
     * @param paramType 参数类型
     * @return 参数列表
     */
    List<LhParams> selectByParamType(@Param("paramType") String paramType);
}