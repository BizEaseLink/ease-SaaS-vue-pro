package cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 编码规则分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class CodeRulePageReqVO extends PageParam {

    @Schema(description = "业务类型编码", example = "SUPPLIER")
    private String bizType;

    @Schema(description = "编码前缀", example = "SUP")
    private String prefix;

    @Schema(description = "重置策略（1按日 2按月 3按年 4不更新）", example = "3")
    private Integer snType;

    @Schema(description = "状态（0开启 1停用）", example = "0")
    private Integer status;

}
