package cn.iocoder.yudao.module.fruit.controller.admin.customer.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 客户分页 Request VO")
@Data
public class CustomerPageReqVO extends PageParam {

    @Schema(description = "客户编码")
    private String code;

    @Schema(description = "客户名称", example = "李四")
    private String name;

    @Schema(description = "联系人", example = "赵六")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactMobile;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "状态（0开启 1停用）", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}