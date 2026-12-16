package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 索赔单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ClaimPageReqVO extends PageParam {

    @Schema(description = "索赔单号")
    private String claimNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

}
