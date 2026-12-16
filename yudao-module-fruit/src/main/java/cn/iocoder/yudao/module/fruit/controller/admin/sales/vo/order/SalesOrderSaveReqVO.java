package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 销售订单新增/修改 Request VO")
@Data
public class SalesOrderSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "订单号（空则按 SALES_ORDER 编码规则自动生成）", example = "SO202612001")
    private String orderNo;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "客户不能为空")
    private Long customerId;

    @Schema(description = "下单时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "下单时间不能为空")
    private LocalDateTime orderTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<SalesOrderItemSaveReqVO> items;

}
