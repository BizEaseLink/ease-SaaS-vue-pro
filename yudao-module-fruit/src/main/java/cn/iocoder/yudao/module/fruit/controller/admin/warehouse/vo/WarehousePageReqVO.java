package cn.iocoder.yudao.module.fruit.controller.admin.warehouse.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 仓库分页 Request VO")
@Data
public class WarehousePageReqVO extends PageParam {

    @Schema(description = "仓库编码")
    private String code;

    @Schema(description = "仓库名称（如 成品仓/原料仓）", example = "芋艿")
    private String name;

    @Schema(description = "仓库类型（RAW=原料库、PRODUCT=产品库）", example = "RAW")
    private String type;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", example = "2")
    private Integer status;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}