package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 库存流水分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryTransactionPageReqVO extends PageParam {

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "流水类型（IN=入库 / OUT=出库 / TRANSFER_IN=调入 / TRANSFER_OUT=调出 / ADJUST=调整）")
    private String transactionType;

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
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime occurredAtStart;

    @Schema(description = "发生时间-止")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime occurredAtEnd;

}
