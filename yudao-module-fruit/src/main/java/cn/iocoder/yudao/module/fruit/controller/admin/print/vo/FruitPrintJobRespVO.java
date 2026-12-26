package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 打印任务 Response VO（BE-8.3）
 */
@Schema(description = "管理后台 - 打印任务 Response VO")
@Data
public class FruitPrintJobRespVO {

    @Schema(description = "任务编号")
    private Long id;
    @Schema(description = "业务类型")
    private String bizType;
    @Schema(description = "来源单据 ID")
    private Long bizId;
    @Schema(description = "标签模板 ID")
    private Long templateId;
    @Schema(description = "模板版本号")
    private Integer templateVersion;
    @Schema(description = "打印份数")
    private Integer printCount;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "打印适配器类型")
    private String adapterType;
    @Schema(description = "打印时间")
    private LocalDateTime printTime;
    @Schema(description = "操作人")
    private String operator;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
