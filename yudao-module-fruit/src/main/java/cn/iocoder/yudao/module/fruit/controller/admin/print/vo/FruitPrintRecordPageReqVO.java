package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 打印记录快照分页 Request VO（BE-8.3）
 */
@Schema(description = "管理后台 - 打印记录快照分页 Request VO")
@Data
public class FruitPrintRecordPageReqVO extends PageParam {

    @Schema(description = "打印任务 ID")
    private Long printJobId;

}
