package cn.iocoder.yudao.module.fruit.dal.mysql.label;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateVersionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 标签模板版本 Mapper（BE-8.2）
 */
@Mapper
public interface FruitLabelTemplateVersionMapper extends BaseMapperX<FruitLabelTemplateVersionDO> {

    default List<FruitLabelTemplateVersionDO> selectListByTemplateId(Long templateId) {
        return selectList(new LambdaQueryWrapperX<FruitLabelTemplateVersionDO>()
                .eq(FruitLabelTemplateVersionDO::getTemplateId, templateId)
                .orderByDesc(FruitLabelTemplateVersionDO::getVersion));
    }

    default FruitLabelTemplateVersionDO selectByTemplateIdAndVersion(Long templateId, Integer version) {
        return selectOne(new LambdaQueryWrapperX<FruitLabelTemplateVersionDO>()
                .eq(FruitLabelTemplateVersionDO::getTemplateId, templateId)
                .eq(FruitLabelTemplateVersionDO::getVersion, version));
    }

}
