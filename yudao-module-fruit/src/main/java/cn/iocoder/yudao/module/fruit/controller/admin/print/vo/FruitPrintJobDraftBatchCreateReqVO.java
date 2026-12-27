package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 批量创建待打印任务 Request VO
 */
@Schema(description = "管理后台 - 批量创建待打印任务 Request VO")
@Data
public class FruitPrintJobDraftBatchCreateReqVO {

    @Schema(description = "待打印任务明细（一条=一张标签）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "待打印任务列表不能为空")
    @Valid
    private List<FruitPrintJobDraftCreateReqVO> items;

}
