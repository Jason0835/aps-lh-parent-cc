package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.MdmSkuLhCapacity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * SKU硫化产能Mapper接口
 * 表名：T_MDM_SKU_LH_CAPACITY
 */
@Mapper
public interface MdmSkuLhCapacityMapper extends BaseMapper<MdmSkuLhCapacity> {

    /**
     * 根据物料编码查询硫化产能
     *
     * @param materialCode 物料编码
     * @return 硫化产能信息
     */
    MdmSkuLhCapacity selectByMaterialCode(@Param("materialCode") String materialCode);

    /**
     * 批量查询硫化产能
     *
     * @param materialCodes 物料编码列表
     * @return 硫化产能列表
     */
    List<MdmSkuLhCapacity> selectByMaterialCodeList(@Param("materialCodes") List<String> materialCodes);

    /**
     * 根据规格编码查询硫化产能列表
     *
     * @param specCode 规格编码
     * @return 硫化产能列表
     */
    List<MdmSkuLhCapacity> selectBySpecCode(@Param("specCode") String specCode);
}