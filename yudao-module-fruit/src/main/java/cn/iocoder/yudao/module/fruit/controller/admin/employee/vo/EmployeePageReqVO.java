package cn.iocoder.yudao.module.fruit.controller.admin.employee.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 员工档案（不登录）分页 Request VO")
@Data
public class EmployeePageReqVO extends PageParam {

    @Schema(description = "员工编码")
    private String code;

    @Schema(description = "员工姓名", example = "王五")
    private String name;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "状态（0开启 1停用；停用不影响历史工资）", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}