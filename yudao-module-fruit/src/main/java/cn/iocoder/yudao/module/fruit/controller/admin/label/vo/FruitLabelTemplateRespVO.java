package cn.iocoder.yudao.module.fruit.controller.admin.label.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 标签模板 Response VO（BE-8.2）
 */
@Schema(description = "管理后台 - 标签模板 Response VO")
@Data
public class FruitLabelTemplateRespVO {

    @Schema(description = "模板编号")
    private Long id;
    @Schema(description = "模板名称")
    private String templateName;
    @Schema(description = "模板编码")
    private String templateCode;
    @Schema(description = "绑定单据类型（空表示通用模板）")
    private String bizType;
    @Schema(description = "标签宽(mm)")
    private BigDecimal sizeWidth;
    @Schema(description = "标签高(mm)")
    private BigDecimal sizeHeight;
    @Schema(description = "打印机类型")
    private String printerType;
    @Schema(description = "当前版本号")
    private Integer currentVersion;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "当前版本模板 JSON")
    private String templateJson;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
