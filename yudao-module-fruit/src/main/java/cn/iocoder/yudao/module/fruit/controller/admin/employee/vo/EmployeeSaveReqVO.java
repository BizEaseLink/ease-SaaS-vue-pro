package cn.iocoder.yudao.module.fruit.controller.admin.employee.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 员工档案（不登录）新增/修改 Request VO")
@Data
public class EmployeeSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5226")
    private Long id;

    @Schema(description = "员工编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @Size(max = 32, message = "编码最长 32 字符")
    private String code;

    @Schema(description = "员工姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "员工姓名不能为空")
    private String name;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "状态（0开启 1停用；停用不影响历史工资）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态（0开启 1停用；停用不影响历史工资）不能为空")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    private String remark;

}