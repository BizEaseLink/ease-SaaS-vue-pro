package cn.iocoder.yudao.module.fruit.controller.admin.label.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 标签模板版本 Response VO（BE-8.2）
 */
@Schema(description = "管理后台 - 标签模板版本 Response VO")
@Data
public class FruitLabelTemplateVersionRespVO {

    @Schema(description = "版本记录编号")
    private Long id;
    @Schema(description = "模板编号")
    private Long templateId;
    @Schema(description = "版本号")
    private Integer version;
    @Schema(description = "模板 JSON 快照")
    private String templateJson;
    @Schema(description = "变更说明")
    private String changeLog;
    @Schema(description = "创建人编号")
    private Long creatorId;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
