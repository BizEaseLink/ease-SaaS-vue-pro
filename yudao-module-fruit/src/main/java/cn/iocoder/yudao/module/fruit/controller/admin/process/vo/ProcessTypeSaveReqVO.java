package cn.iocoder.yudao.module.fruit.controller.admin.process.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 工序字典新增/修改 Request VO")
@Data
public class ProcessTypeSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20655")
    private Long id;

    @Schema(description = "工序编码（如 PEEL_CORE）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "工序编码（如 PEEL_CORE）不能为空")
    private String code;

    @Schema(description = "工序名称（如 去皮去心）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "工序名称（如 去皮去心）不能为空")
    private String name;

    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "显示顺序不能为空")
    private Integer sort;

    @Schema(description = "状态（0开启 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态（0开启 1停用）不能为空")
    private Integer status;

    @Schema(description = "备注", example = "随便")
    private String remark;

}