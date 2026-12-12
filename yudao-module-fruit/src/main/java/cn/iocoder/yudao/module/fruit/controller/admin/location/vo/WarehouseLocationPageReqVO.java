package cn.iocoder.yudao.module.fruit.controller.admin.location.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 库位/冰库分区分页 Request VO")
@Data
public class WarehouseLocationPageReqVO extends PageParam {

    @Schema(description = "仓库编号（fruit_warehouse.id）", example = "19633")
    private Long warehouseId;

    @Schema(description = "库位编码（仓库内唯一）")
    private String code;

    @Schema(description = "库位名称（如 一号冰库 A 区）", example = "赵六")
    private String name;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}