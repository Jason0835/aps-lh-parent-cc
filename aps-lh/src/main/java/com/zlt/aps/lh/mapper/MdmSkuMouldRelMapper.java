package com.zlt.aps.lh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zlt.aps.lh.entity.MdmSkuMouldRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * SKU与模具关系Mapper接口
 * 表名：T_MDM_SKU_MOULD_REL
 */
@Mapper
public interface MdmSkuMouldRelMapper extends BaseMapper<MdmSkuMouldRel> {

    /**
     * 根据物料编码查询模具关系列表
     *
     * @param materialCode 物料编码
     * @return 模具关系列表
     */
    List<MdmSkuMouldRel> selectByMaterialCode(@Param("materialCode") String materialCode);

    /**
     * 根据模具号查询使用该模具的SKU列表
     *
     * @param mouldNo 模具号
     * @return SKU列表
     */
    List<MdmSkuMouldRel> selectByMouldNo(@Param("mouldNo") String mouldNo);

    /**
     * 根据物料编码列表批量查询模具关系
     *
     * @param materialCodes 物料编码列表
     * @return 模具关系列表
     */
    List<MdmSkuMouldRel> selectByMaterialCodeList(@Param("materialCodes") List<String> materialCodes);

    /**
     * 根据规格和花纹查询可用模具
     *
     * @param specCode  规格编码
     * @param pattern   花纹
     * @return 可用模具列表
     */
    List<MdmSkuMouldRel> selectAvailableMoulds(@Param("specCode") String specCode,
                                                @Param("pattern") String pattern);
}