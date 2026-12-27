package cn.iocoder.yudao.module.fruit.dal.mysql.word;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.word.FruitWordReportRecordDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * Word 单据报告生成记录 Mapper
 */
@Mapper
public interface FruitWordReportRecordMapper extends BaseMapperX<FruitWordReportRecordDO> {

    default FruitWordReportRecordDO selectByTypeAndBizNo(String reportType, String bizNo) {
        return selectOne(new LambdaQueryWrapperX<FruitWordReportRecordDO>()
                .eq(FruitWordReportRecordDO::getReportType, reportType)
                .eq(FruitWordReportRecordDO::getBizNo, bizNo)
                .orderByAsc(FruitWordReportRecordDO::getId)
                .last("LIMIT 1"));
    }

    default PageResult<FruitWordReportRecordDO> selectPage(FruitWordReportRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitWordReportRecordDO>()
                .eqIfPresent(FruitWordReportRecordDO::getReportType, reqVO.getReportType())
                .likeIfPresent(FruitWordReportRecordDO::getBizNo, reqVO.getBizNo())
                .and(StrUtil.isNotBlank(reqVO.getKeyword()), w -> w
                        .like(FruitWordReportRecordDO::getBizNo, reqVO.getKeyword())
                        .or().like(FruitWordReportRecordDO::getCustomerName, reqVO.getKeyword())
                        .or().like(FruitWordReportRecordDO::getTitle, reqVO.getKeyword()))
                .betweenIfPresent(FruitWordReportRecordDO::getCreateTime,
                        reqVO.getCreateTimeStart(), reqVO.getCreateTimeEnd())
                .orderByDesc(FruitWordReportRecordDO::getId));
    }

}
