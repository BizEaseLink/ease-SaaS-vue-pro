package cn.iocoder.yudao.module.fruit.dal.mysql.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.backup.FruitBackupDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 数据备份记录 Mapper（BE-8.7）
 */
@Mapper
public interface FruitBackupMapper extends BaseMapperX<FruitBackupDO> {

    default PageResult<FruitBackupDO> selectPage(FruitBackupPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FruitBackupDO>()
                .eqIfPresent(FruitBackupDO::getStatus, reqVO.getStatus())
                .eqIfPresent(FruitBackupDO::getTriggerType, reqVO.getTriggerType())
                .betweenIfPresent(FruitBackupDO::getStartTime, reqVO.getStartTime())
                .orderByDesc(FruitBackupDO::getId));
    }

    default FruitBackupDO selectByBackupNo(String backupNo) {
        return selectOne(new LambdaQueryWrapperX<FruitBackupDO>().eq(FruitBackupDO::getBackupNo, backupNo));
    }

    default Long selectCountByStartTimeBetween(LocalDateTime start, LocalDateTime end) {
        return selectCount(new LambdaQueryWrapperX<FruitBackupDO>()
                .betweenIfPresent(FruitBackupDO::getStartTime, start, end));
    }

}
