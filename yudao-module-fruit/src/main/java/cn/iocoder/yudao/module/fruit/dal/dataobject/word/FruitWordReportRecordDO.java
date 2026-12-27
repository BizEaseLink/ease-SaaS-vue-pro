package cn.iocoder.yudao.module.fruit.dal.dataobject.word;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Word 单据报告生成记录 DO（数据结构快照）
 */
@TableName("fruit_word_report_record")
@KeySequence("fruit_word_report_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitWordReportRecordDO extends BaseDO {

    @TableId
    private Long id;
    /** 报告类型：STATEMENT / DELIVERY / INSPECTION / QUOTATION */
    private String reportType;
    /** 业务单号 */
    private String bizNo;
    /** 记录标题 */
    private String title;
    /** 客户编号 */
    private Long customerId;
    /** 客户名称 */
    private String customerName;
    /** 生成参数 JSON */
    private String paramsJson;
    /** 渲染数据快照 JSON */
    private String dataJson;

}
