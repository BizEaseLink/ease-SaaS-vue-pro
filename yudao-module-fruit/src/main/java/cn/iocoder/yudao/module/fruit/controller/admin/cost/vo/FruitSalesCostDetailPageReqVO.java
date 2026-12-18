package cn.iocoder.yudao.module.fruit.controller.admin.cost.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.*;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 销售出库成本快照分页查询 Request VO
 *
 * @author backend-dev
 */
@Schema(description = "管理后台 - 销售出库成本快照分页查询 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class FruitSalesCostDetailPageReqVO extends PageParam {

    @Schema(description = "发货单头编号", example = "1024")
    private Long deliveryId;

    @Schema(description = "出库批次编号", example = "2048")
    private Long batchId;

    @Schema(description = "产品快照编号", example = "4096")
    private Long productId;

    @Schema(description = "核算状态（ESTIMATED/PENDING）", example = "ESTIMATED")
    private String calcStatus;

}
