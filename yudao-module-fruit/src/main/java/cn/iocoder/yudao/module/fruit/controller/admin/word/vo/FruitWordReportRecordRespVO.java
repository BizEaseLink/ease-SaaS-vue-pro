package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - Word 报告生成记录 Response VO")
@Data
public class FruitWordReportRecordRespVO {

    private Long id;
    @Schema(description = "报告类型：STATEMENT/DELIVERY/INSPECTION/QUOTATION")
    private String reportType;
    @Schema(description = "业务单号")
    private String bizNo;
    @Schema(description = "记录标题")
    private String title;
    private Long customerId;
    private String customerName;
    @Schema(description = "生成参数 JSON（详情时返回）")
    private String paramsJson;
    @Schema(description = "渲染数据快照 JSON（详情时返回）")
    private String dataJson;
    private String creator;
    private LocalDateTime createTime;

}
