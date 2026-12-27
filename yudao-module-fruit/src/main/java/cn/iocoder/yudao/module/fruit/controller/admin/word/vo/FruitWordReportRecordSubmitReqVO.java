package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Schema(description = "管理后台 - Word 报告打印/PDF 提交记录 Request VO（同一单据只记一次）")
@Data
public class FruitWordReportRecordSubmitReqVO {

    @Schema(description = "报告类型：STATEMENT/DELIVERY/INSPECTION/QUOTATION", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "报告类型不能为空")
    private String reportType;

    @Schema(description = "业务单号（去重键）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "业务单号不能为空")
    private String bizNo;

    private String title;
    private Long customerId;
    private String customerName;
    private String paramsJson;
    private String dataJson;

}
