package cn.iocoder.yudao.module.fruit.job.backup;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupRespVO;
import cn.iocoder.yudao.module.fruit.service.backup.FruitBackupService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 每日数据备份 Job（BE-8.7 / D41）
 *
 * 实例级备份任务：不使用 @TenantJob（备份覆盖整库，与租户无关）。
 * 需在 Quartz 定时任务中配置本 JobHandler 的每日执行 cron，并配置 fruit.backup.enabled=true。
 */
@Component
public class FruitBackupJob implements JobHandler {

    @Resource
    private FruitBackupService backupService;

    @Override
    public String execute(String param) {
        FruitBackupRespVO result = backupService.triggerBackup("SCHEDULER", "scheduler");
        return String.format("数据备份：%s，文件 %s，耗时 %s ms", result.getStatus(),
                result.getFileName(), result.getDurationMs());
    }

}
