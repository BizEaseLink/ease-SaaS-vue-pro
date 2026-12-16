package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.returns;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 销售退货单新增/修改 Request VO")
@Data
public class SalesReturnSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "退货单号（空则按 SALES_RETURN 编码规则自动生成）", example = "RT202612001")
    private String returnNo;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "客户不能为空")
    private Long customerId;

    @Schema(description = "关联原发货单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29007")
    @NotNull(message = "关联发货单不能为空")
    private Long deliveryId;

    @Schema(description = "退货入库仓库编号（产品库）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "退货入库仓库不能为空")
    private Long warehouseId;

    @Schema(description = "退货入库库位编号（属于所选仓库，0=无库位哨兵）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "退货入库库位不能为空")
    private Long locationId;

    @Schema(description = "退货时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "退货时间不能为空")
    private LocalDateTime returnTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "退货明细不能为空")
    @Valid
    private List<SalesReturnItemSaveReqVO> items;

}
