package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 库存盘点单新增/修改 Request VO")
@Data
public class InventoryCheckSaveReqVO {

    @Schema(description = "编号", example = "29009")
    private Long id;

    @Schema(description = "盘点单号（空则按 INVENTORY_CHECK 编码规则自动生成）", example = "IC202612001")
    private String checkNo;

    @Schema(description = "盘点仓库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "盘点仓库编号不能为空")
    private Long warehouseId;

    @Schema(description = "盘点时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "盘点时间不能为空")
    private LocalDateTime checkTime;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "盘点明细不能为空")
    @Valid
    private List<InventoryCheckItemSaveReqVO> items;

}
