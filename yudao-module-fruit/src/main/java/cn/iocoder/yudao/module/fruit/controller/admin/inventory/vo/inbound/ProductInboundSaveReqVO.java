package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 成品入库单新增/修改 Request VO")
@Data
public class ProductInboundSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "入库单号（空则按 PRODUCT_INBOUND 编码规则自动生成）", example = "PI202612001")
    private String inboundNo;

    @Schema(description = "生产批次编号（单批次，INV-21）", requiredMode = Schema.RequiredMode.REQUIRED, example = "3072")
    @NotNull(message = "生产批次编号不能为空")
    private Long batchId;

    @Schema(description = "入库仓库编号（产品库 PRODUCT，INV-22）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "入库仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "入库库位编号（属于所选仓库，0=无库位哨兵）", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "入库库位编号不能为空")
    private Long locationId;

    @Schema(description = "入库时间（FIFO 依据，D18）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "入库时间不能为空")
    private LocalDateTime inboundTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "入库明细不能为空")
    @Valid
    private List<ProductInboundItemSaveReqVO> items;

}
