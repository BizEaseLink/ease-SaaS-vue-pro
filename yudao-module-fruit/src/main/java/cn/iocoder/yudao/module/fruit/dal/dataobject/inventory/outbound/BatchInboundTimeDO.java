package cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound;

import lombok.*;
import java.time.LocalDateTime;

/**
 * 批次最早入库时间（FIFO 排序键查询结果，仅投影，不映射表）
 *
 * @author backend-dev
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchInboundTimeDO {

    /**
     * 批次编号
     */
    private Long batchId;
    /**
     * 该批次最早入库时间（fruit_product_inbound.inbound_time 的 MIN，仅 CONFIRMED）
     */
    private LocalDateTime inboundTime;

}
