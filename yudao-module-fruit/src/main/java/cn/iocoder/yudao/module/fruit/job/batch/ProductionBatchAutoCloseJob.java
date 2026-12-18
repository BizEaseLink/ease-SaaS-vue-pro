package cn.iocoder.yudao.module.fruit.job.batch;

import cn.iocoder.yudao.framework.quartz.core.handler.JobHandler;
import cn.iocoder.yudao.framework.tenant.core.job.TenantJob;
import cn.iocoder.yudao.module.fruit.service.batch.ProductionBatchService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 生产批次自动关闭 Job：最后生产日超 7 天的 OPEN 批次自动置 CLOSED（INV-29）
 *
 * @author backend-dev
 */
@Component
public class ProductionBatchAutoCloseJob implements JobHandler {

    @Resource
    private ProductionBatchService batchService;

    @Override
    @TenantJob
    public String execute(String param) {
        int count = batchService.autoCloseExpiredBatches();
        return String.format("生产批次自动关闭：关闭 %s 个过期批次", count);
    }

}
