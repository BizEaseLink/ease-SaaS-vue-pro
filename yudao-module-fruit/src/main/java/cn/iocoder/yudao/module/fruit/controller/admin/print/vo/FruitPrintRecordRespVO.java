package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 打印记录快照 Response VO（BE-8.3）
 */
@Schema(description = "管理后台 - 打印记录快照 Response VO")
@Data
public class FruitPrintRecordRespVO {

    @Schema(description = "记录编号")
    private Long id;
    @Schema(description = "打印任务 ID")
    private Long printJobId;
    @Schema(description = "模板 JSON 快照")
    private String templateSnapshot;
    @Schema(description = "注入后的打印数据快照")
    private String dataSnapshot;
    @Schema(description = "实际打印份数")
    private Integer printCount;
    @Schema(description = "打印方式")
    private String adapterType;
    @Schema(description = "热敏打印分辨率")
    private String printDpi;
    @Schema(description = "热敏打印指令集")
    private String printCommand;
    @Schema(description = "蓝牙打印机名称")
    private String deviceName;
    @Schema(description = "打印时间")
    private LocalDateTime printTime;
    @Schema(description = "操作人")
    private String operator;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
