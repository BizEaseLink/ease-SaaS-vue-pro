package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 执行待打印任务 Request VO（先保存最终值，再冻结快照并打印）
 */
@Schema(description = "管理后台 - 执行待打印任务 Request VO")
@Data
public class FruitPrintJobExecuteReqVO {

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "任务编号不能为空")
    private Long id;

    @Schema(description = "最终打印份数")
    private Integer printCount;

    @Schema(description = "最终表单与页面数据")
    private Map<String, Object> data;

    @Schema(description = "打印方式：BROWSER 普通打印 / BLUETOOTH 蓝牙热敏打印")
    private String adapterType;

    @Schema(description = "热敏打印分辨率：DEFAULT / 203 / 300")
    private String dpi;

    @Schema(description = "热敏打印指令集：DEFAULT / TSPL / CPCL / ESC / ZPL / PPLB")
    private String command;

    @Schema(description = "蓝牙打印机名称")
    private String deviceName;

}
