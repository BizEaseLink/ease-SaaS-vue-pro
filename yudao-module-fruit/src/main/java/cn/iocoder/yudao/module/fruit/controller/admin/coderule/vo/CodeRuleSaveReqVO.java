package cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.*;

@Schema(description = "管理后台 - 编码规则新增/修改 Request VO")
@Data
public class CodeRuleSaveReqVO {

    @Schema(description = "编号（更新时必填，创建不传）", example = "1")
    private Long id;

    @Schema(description = "业务类型编码（创建时必填，创建后不可改）", requiredMode = Schema.RequiredMode.REQUIRED, example = "SUPPLIER")
    @Size(max = 32, message = "业务类型编码最长 32 字符")
    private String bizType;

    @Schema(description = "编码前缀", example = "SUP")
    @Size(max = 16, message = "编码前缀最长 16 字符")
    private String prefix;

    @Schema(description = "编码模板（yyyy/yy/mm/dd/hh 与字面量）", example = "yyyy")
    @Size(max = 64, message = "编码模板最长 64 字符")
    private String template;

    @Schema(description = "重置策略（1按日 2按月 3按年 4不更新）", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    @NotNull(message = "重置策略不能为空")
    @Range(min = 1, max = 4, message = "重置策略只允许 1-4")
    private Integer snType;

    @Schema(description = "流水号位数（1-10）", requiredMode = Schema.RequiredMode.REQUIRED, example = "4")
    @NotNull(message = "流水号位数不能为空")
    @Range(min = 1, max = 10, message = "流水号位数只允许 1-10")
    private Integer snLength;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注（规则用途说明）", example = "供应商编码，新增供应商不填 code 自动生成")
    @Size(max = 255, message = "备注最长 255 字符")
    private String remark;

}
