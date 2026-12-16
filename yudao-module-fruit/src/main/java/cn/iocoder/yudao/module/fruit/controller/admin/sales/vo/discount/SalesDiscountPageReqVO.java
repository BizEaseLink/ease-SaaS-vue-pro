package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.discount;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 销售折让单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class SalesDiscountPageReqVO extends PageParam {

    @Schema(description = "折让单号")
    private String discountNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "状态（DRAFT/CONFIRMED/CANCELLED）", example = "DRAFT")
    private String status;

}
