package cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 库存余额分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryBalancePageReqVO extends PageParam {

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "批次编号")
    private Long batchId;

    @Schema(description = "仓库编号")
    private Long warehouseId;

    @Schema(description = "库位编号")
    private Long locationId;

    @Schema(description = "仓库类型（RAW=原料库 / PRODUCT=产品库，FRUIT_WAREHOUSE_TYPE 字典）")
    private String warehouseType;

    @Schema(description = "产品分类（RAW/SEMI_FINISHED/FINISHED/OTHER，FRUIT_PRODUCT_CATEGORY 字典）")
    private String productCategory;

}
