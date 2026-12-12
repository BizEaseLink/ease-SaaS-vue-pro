package cn.iocoder.yudao.module.fruit.controller.admin.account.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 收付款结算账户新增/修改 Request VO")
@Data
public class SettlementAccountSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1792")
    private Long id;

    @Schema(description = "账户编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 32, message = "编码最长 32 字符")
    private String code;

    @Schema(description = "账户名称（如 现金/微信/工行尾号1234）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "账户名称（如 现金/微信/工行尾号1234）不能为空")
    private String name;

    @Schema(description = "账号/卡号（可空）")
    private String accountNo;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "显示顺序不能为空")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态（0开启 1停用）不能为空")
    private Integer status;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}