package cn.iocoder.yudao.module.fruit.controller.admin.customer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 客户新增/修改 Request VO")
@Data
public class CustomerSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "15121")
    private Long id;

    @Schema(description = "客户编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 32, message = "编码最长 32 字符")
    private String code;

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "客户名称不能为空")
    private String name;

    @Schema(description = "联系人", example = "赵六")
    private String contactName;

    @Schema(description = "联系电话")
    private String contactMobile;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态（0开启 1停用）不能为空")
    private Integer status;

    @Schema(description = "备注", example = "你猜")
    private String remark;

}