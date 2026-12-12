package cn.iocoder.yudao.module.fruit.dal.mysql.process;

import java.util.*;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.fruit.dal.dataobject.process.ProcessTypeDO;
import org.apache.ibatis.annotations.Mapper;
import cn.iocoder.yudao.module.fruit.controller.admin.process.vo.*;

/**
 * 工序字典 Mapper
 *
 * @author backend-dev
 */
@Mapper
public interface ProcessTypeMapper extends BaseMapperX<ProcessTypeDO> {

    default PageResult<ProcessTypeDO> selectPage(ProcessTypePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessTypeDO>()
                .eqIfPresent(ProcessTypeDO::getCode, reqVO.getCode())
                .likeIfPresent(ProcessTypeDO::getName, reqVO.getName())
                .eqIfPresent(ProcessTypeDO::getSort, reqVO.getSort())
                .eqIfPresent(ProcessTypeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ProcessTypeDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ProcessTypeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProcessTypeDO::getId));
    }



    // [D13-A] 含已删除行的编码查询（raw SQL 绕过逻辑删除，租户拦截器自动追加 tenant_id）
    @org.apache.ibatis.annotations.Select("SELECT * FROM fruit_process_type WHERE code = #{code} LIMIT 1")
    ProcessTypeDO selectByCodeIncludeDeleted(@org.apache.ibatis.annotations.Param("code") String code);

    default ProcessTypeDO selectByCode(String code) {
        return selectOne(ProcessTypeDO::getCode, code);
    }

}
