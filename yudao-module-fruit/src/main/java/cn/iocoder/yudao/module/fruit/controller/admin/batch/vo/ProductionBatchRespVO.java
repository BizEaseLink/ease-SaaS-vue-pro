package cn.iocoder.yudao.module.fruit.controller.admin.batch.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 生产批次 Response VO")
@Data
public class ProductionBatchRespVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "批次号", example = "20261213001")
    private String batchNo;

    @Schema(description = "品种编号", example = "1024")
    private Long fruitTypeId;

    @Schema(description = "创建日")
    private LocalDate startDate;

    @Schema(description = "最后生产日（仅由实际生产记录更新）")
    private LocalDate lastProductionDate;

    @Schema(description = "状态（OPEN/CLOSED/ARCHIVED）", example = "OPEN")
    private String status;

    @Schema(description = "关闭原因")
    private String closeReason;

    @Schema(description = "重开原因")
    private String reopenReason;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
