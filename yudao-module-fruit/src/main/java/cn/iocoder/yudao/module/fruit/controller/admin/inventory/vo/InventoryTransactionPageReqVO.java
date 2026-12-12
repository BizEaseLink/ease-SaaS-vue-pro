package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 库存流水分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryTransactionPageReqVO extends PageParam {

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "来源单据类型")
    private String sourceType;

    @Schema(description = "来源单据编号")
    private Long sourceId;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "批次编号")
    private Long batchId;

    @Schema(description = "仓库编号")
    private Long warehouseId;

    @Schema(description = "库位编号")
    private Long locationId;

    @Schema(description = "发生时间-起")
    private LocalDateTime occurredAtStart;

    @Schema(description = "发生时间-止")
    private LocalDateTime occurredAtEnd;

}
