package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 打印任务分页 Request VO（BE-8.3）
 */
@Schema(description = "管理后台 - 打印任务分页 Request VO")
@Data
public class FruitPrintJobPageReqVO extends PageParam {

    @Schema(description = "业务类型（LABEL / DOCUMENT / WORD）")
    private String bizType;

    @Schema(description = "来源单据 ID")
    private Long bizId;

    @Schema(description = "标签模板 ID")
    private Long templateId;

    @Schema(description = "状态（PENDING / PRINTING / SUCCESS / FAILED）")
    private String status;

}
