package cn.iocoder.yudao.module.fruit.dal.mysql.print;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.print.FruitPrintRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 打印记录快照 Mapper（BE-8.3）
 */
@Mapper
public interface FruitPrintRecordMapper extends BaseMapperX<FruitPrintRecordDO> {

    default PageResult<FruitPrintRecordDO> selectPage(FruitPrintRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitPrintRecordDO>()
                .eqIfPresent(FruitPrintRecordDO::getPrintJobId, reqVO.getPrintJobId())
                .likeIfPresent(FruitPrintRecordDO::getOperator, reqVO.getOperator())
                .betweenIfPresent(FruitPrintRecordDO::getPrintTime, reqVO.getPrintTimeStart(), reqVO.getPrintTimeEnd())
                .orderByDesc(FruitPrintRecordDO::getId));
    }

    default List<FruitPrintRecordDO> selectListByPrintJobId(Long printJobId) {
        return selectList(new LambdaQueryWrapperX<FruitPrintRecordDO>()
                .eq(FruitPrintRecordDO::getPrintJobId, printJobId)
                .orderByAsc(FruitPrintRecordDO::getId));
    }

}
