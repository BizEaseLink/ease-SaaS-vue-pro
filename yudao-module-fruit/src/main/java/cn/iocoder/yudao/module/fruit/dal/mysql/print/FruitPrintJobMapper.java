package cn.iocoder.yudao.module.fruit.dal.mysql.print;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.print.FruitPrintJobDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 打印任务 Mapper（BE-8.3）
 */
@Mapper
public interface FruitPrintJobMapper extends BaseMapperX<FruitPrintJobDO> {

    default PageResult<FruitPrintJobDO> selectPage(FruitPrintJobPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitPrintJobDO>()
                .eqIfPresent(FruitPrintJobDO::getBizType, reqVO.getBizType())
                .eqIfPresent(FruitPrintJobDO::getBizId, reqVO.getBizId())
                .eqIfPresent(FruitPrintJobDO::getTemplateId, reqVO.getTemplateId())
                .eqIfPresent(FruitPrintJobDO::getStatus, reqVO.getStatus())
                .likeIfPresent(FruitPrintJobDO::getOperator, reqVO.getOperator())
                .betweenIfPresent(FruitPrintJobDO::getCreateTime, reqVO.getCreateTimeStart(), reqVO.getCreateTimeEnd())
                .betweenIfPresent(FruitPrintJobDO::getPrintTime, reqVO.getPrintTimeStart(), reqVO.getPrintTimeEnd())
                .orderByDesc(FruitPrintJobDO::getId));
    }

}
