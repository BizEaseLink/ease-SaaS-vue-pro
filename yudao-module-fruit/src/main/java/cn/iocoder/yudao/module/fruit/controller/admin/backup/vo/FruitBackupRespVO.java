package cn.iocoder.yudao.module.fruit.controller.admin.backup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 备份记录 Response VO（BE-8.7）
 */
@Schema(description = "管理后台 - 备份记录 Response VO")
@Data
public class FruitBackupRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "备份单号")
    private String backupNo;

    @Schema(description = "备份文件名")
    private String fileName;

    @Schema(description = "文件大小（字节）")
    private Long fileSize;

    @Schema(description = "触发方式（MANUAL / SCHEDULER）")
    private String triggerType;

    @Schema(description = "状态（SUCCESS / FAILED）")
    private String status;

    @Schema(description = "耗时（毫秒）")
    private Integer durationMs;

    @Schema(description = "失败原因")
    private String errorMessage;

    @Schema(description = "操作人")
    private String operator;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
