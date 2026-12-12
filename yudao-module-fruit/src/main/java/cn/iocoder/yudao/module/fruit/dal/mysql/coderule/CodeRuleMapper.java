package cn.iocoder.yudao.module.fruit.dal.mysql.coderule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRulePageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.coderule.CodeRuleDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 编码规则 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface CodeRuleMapper extends BaseMapperX<CodeRuleDO> {

    default PageResult<CodeRuleDO> selectPage(CodeRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CodeRuleDO>()
                .eqIfPresent(CodeRuleDO::getBizType, reqVO.getBizType())
                .likeIfPresent(CodeRuleDO::getPrefix, reqVO.getPrefix())
                .eqIfPresent(CodeRuleDO::getSnType, reqVO.getSnType())
                .eqIfPresent(CodeRuleDO::getStatus, reqVO.getStatus())
                .orderByAsc(CodeRuleDO::getId));
    }

    /**
     * 取号专用查询：行锁 + 含租户 + 显式 deleted=0（原生 SQL 绕逻辑删除自动过滤）
     *
     * 必须在事务内调用，配合 FOR UPDATE 串行化同一 biz_type 的取号
     */
    @Select("SELECT * FROM fruit_code_rule WHERE biz_type = #{bizType} AND tenant_id = #{tenantId} AND deleted = 0 FOR UPDATE")
    CodeRuleDO selectByBizTypeForUpdate(@Param("bizType") String bizType, @Param("tenantId") Long tenantId);

    /**
     * 含已删除行的 biz_type 查询（D13 预检：已删除的 biz_type 暂不可复用）
     */
    @Select("SELECT * FROM fruit_code_rule WHERE biz_type = #{bizType} AND tenant_id = #{tenantId} LIMIT 1")
    CodeRuleDO selectByBizTypeIncludeDeleted(@Param("bizType") String bizType, @Param("tenantId") Long tenantId);

}
