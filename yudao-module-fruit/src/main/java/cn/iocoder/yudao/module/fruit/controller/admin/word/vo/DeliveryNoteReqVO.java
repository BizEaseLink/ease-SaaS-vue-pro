package cn.iocoder.yudao.module.fruit.controller.admin.word.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 出货单生成 Request VO")
@Data
public class DeliveryNoteReqVO {

    @Schema(description = "发货单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "发货单不能为空")
    private Long deliveryId;

}
