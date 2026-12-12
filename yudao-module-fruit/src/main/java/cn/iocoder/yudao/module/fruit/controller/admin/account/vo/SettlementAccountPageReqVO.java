package cn.iocoder.yudao.module.fruit.controller.admin.account.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 收付款结算账户分页 Request VO")
@Data
public class SettlementAccountPageReqVO extends PageParam {

    @Schema(description = "账户编码")
    private String code;

    @Schema(description = "账户名称（如 现金/微信/工行尾号1234）", example = "张三")
    private String name;

    @Schema(description = "账号/卡号（可空）")
    private String accountNo;

    @Schema(description = "显示顺序")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}