package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 成品出库单新增/修改 Request VO")
@Data
public class ProductOutboundSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "出库单号（空则按 PRODUCT_OUTBOUND 编码规则自动生成）", example = "PO202612001")
    private String outboundNo;

    @Schema(description = "出库仓库编号（产品库）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "出库仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "出库库位编号（属于所选仓库，0=无库位哨兵）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "出库库位编号不能为空")
    private Long locationId;

    @Schema(description = "出库时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "出库时间不能为空")
    private LocalDateTime outboundTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "出库明细不能为空")
    @Valid
    private List<ProductOutboundItemSaveReqVO> items;

}
