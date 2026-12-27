package cn.iocoder.yudao.module.fruit.controller.admin.label.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 标签模板分页 Request VO（BE-8.2）
 */
@Schema(description = "管理后台 - 标签模板分页 Request VO")
@Data
public class FruitLabelTemplatePageReqVO extends PageParam {

    @Schema(description = "模板名称（模糊）")
    private String templateName;

    @Schema(description = "模板编码（模糊）")
    private String templateCode;

    @Schema(description = "绑定单据类型（精确，空表示不筛选）")
    private String bizType;

    @Schema(description = "状态（ENABLED / DISABLED）")
    private String status;

}
