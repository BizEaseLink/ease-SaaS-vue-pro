package cn.iocoder.yudao.module.fruit.dal.mysql.label;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplatePageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 标签模板 Mapper（BE-8.2）
 */
@Mapper
public interface FruitLabelTemplateMapper extends BaseMapperX<FruitLabelTemplateDO> {

    default PageResult<FruitLabelTemplateDO> selectPage(FruitLabelTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitLabelTemplateDO>()
                .likeIfPresent(FruitLabelTemplateDO::getTemplateName, reqVO.getTemplateName())
                .likeIfPresent(FruitLabelTemplateDO::getTemplateCode, reqVO.getTemplateCode())
                .eqIfPresent(FruitLabelTemplateDO::getStatus, reqVO.getStatus())
                .orderByDesc(FruitLabelTemplateDO::getId));
    }

    /**
     * D13：编码唯一检查包含已删除行（已删除编码暂不可复用）
     */
    default FruitLabelTemplateDO selectByCodeIncludeDeleted(String code) {
        return selectOne(new LambdaQueryWrapperX<FruitLabelTemplateDO>()
                .eq(FruitLabelTemplateDO::getTemplateCode, code));
    }

}
