package cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 编码规则 Response VO")
@Data
public class CodeRuleRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "业务类型编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "SUPPLIER")
    private String bizType;

    @Schema(description = "编码前缀", example = "SUP")
    private String prefix;

    @Schema(description = "编码模板（yyyy/yy/mm/dd/hh 与字面量）", example = "yyyy")
    private String template;

    @Schema(description = "重置策略（1按日 2按月 3按年 4不更新）", example = "3")
    private Integer snType;

    @Schema(description = "流水号位数（1-10）", example = "4")
    private Integer snLength;

    @Schema(description = "当前序号（只读）", example = "12")
    private Integer currentSn;

    @Schema(description = "上次重置周期键（只读）", example = "2026")
    private String lastResetKey;

    @Schema(description = "是否内置规则（不可删可改）", example = "true")
    private Boolean isSystem;

    @Schema(description = "状态（0开启 1停用）", example = "0")
    private Integer status;

    @Schema(description = "备注（规则用途说明）", example = "供应商编码，新增供应商不填 code 自动生成")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
