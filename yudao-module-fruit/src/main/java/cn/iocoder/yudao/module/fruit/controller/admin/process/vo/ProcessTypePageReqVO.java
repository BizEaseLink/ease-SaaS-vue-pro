package cn.iocoder.yudao.module.fruit.controller.admin.process.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 工序字典分页 Request VO")
@Data
public class ProcessTypePageReqVO extends PageParam {

    @Schema(description = "工序编码（如 PEEL_CORE）")
    private String code;

    @Schema(description = "工序名称（如 去皮去心）", example = "张三")
    private String name;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}