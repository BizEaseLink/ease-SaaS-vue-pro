package cn.iocoder.yudao.module.fruit.service.backup;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupRespVO;

/**
 * 数据备份服务（BE-8.7）
 */
public interface FruitBackupService {

    /** 分页查询备份记录 */
    PageResult<FruitBackupRespVO> pageBackup(FruitBackupPageReqVO pageReqVO);

    /** 触发备份并落库备份记录 */
    FruitBackupRespVO triggerBackup(String triggerType, String operator);

}
