package cn.iocoder.yudao.module.fruit.dal.mysql.label;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplatePageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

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
                // 按单据类型筛选时，同时包含通用模板（biz_type 为空的历史/通用模板）
                .and(StrUtil.isNotBlank(reqVO.getBizType()), w -> w.eq(FruitLabelTemplateDO::getBizType, reqVO.getBizType())
                        .or().isNull(FruitLabelTemplateDO::getBizType))
                .orderByDesc(FruitLabelTemplateDO::getId));
    }

    /**
     * D13：编码唯一检查包含已删除行（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
     */
    @Select("SELECT * FROM fruit_label_template WHERE template_code = #{code} LIMIT 1")
    FruitLabelTemplateDO selectByCodeIncludeDeleted(@Param("code") String code);

}
