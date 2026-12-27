package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.delivery;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 销售发货单新增/修改 Request VO")
@Data
public class SalesDeliverySaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "发货单号（空则按 SALES_DELIVERY 编码规则自动生成）", example = "SD202612001")
    private String deliveryNo;

    @Schema(description = "关联销售订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29008")
    @NotNull(message = "关联订单不能为空")
    private Long orderId;

    @Schema(description = "出库仓库编号（产品库）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "出库仓库不能为空")
    private Long warehouseId;

    @Schema(description = "出库库位编号（属于所选仓库，0=无库位哨兵）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "出库库位不能为空")
    private Long locationId;

    @Schema(description = "发货时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "发货时间不能为空")
    private LocalDateTime deliveryTime;

    @Schema(description = "司机姓名", example = "张三")
    private String driverName;

    @Schema(description = "司机电话", example = "13800000000")
    private String driverPhone;

    @Schema(description = "车牌号", example = "粤B12345")
    private String vehicleNo;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "发货明细不能为空")
    @Valid
    private List<SalesDeliveryItemSaveReqVO> items;

}
