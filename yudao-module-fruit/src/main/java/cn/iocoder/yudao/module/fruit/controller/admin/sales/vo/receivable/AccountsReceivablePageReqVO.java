package cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receivable;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Schema(description = "管理后台 - 应收记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AccountsReceivablePageReqVO extends PageParam {

    @Schema(description = "应收单号")
    private String arNo;

    @Schema(description = "客户编号", example = "2048")
    private Long customerId;

    @Schema(description = "状态列表（OPEN/PARTIAL/FULLY_SETTLED），多选")
    private List<String> status;

    @Schema(description = "编号-起（用于最早优先排序辅助）", example = "1")
    private Long idStart;

}
