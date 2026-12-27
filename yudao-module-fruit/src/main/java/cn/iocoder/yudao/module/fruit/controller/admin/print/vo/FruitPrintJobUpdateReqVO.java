package cn.iocoder.yudao.module.fruit.controller.admin.print.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 修改待打印任务 Request VO（份数 / 表单与页面数据）
 */
@Schema(description = "管理后台 - 修改待打印任务 Request VO")
@Data
public class FruitPrintJobUpdateReqVO {

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "任务编号不能为空")
    private Long id;

    @Schema(description = "标签/明细标题")
    private String labelTitle;

    @Schema(description = "打印份数（1-1000）")
    private Integer printCount;

    @Schema(description = "表单值 + 动态字段 + 预览最终值")
    private Map<String, Object> data;

}
