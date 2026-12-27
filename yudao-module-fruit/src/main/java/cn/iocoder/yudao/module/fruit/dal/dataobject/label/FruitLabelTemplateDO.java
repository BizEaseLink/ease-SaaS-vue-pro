package cn.iocoder.yudao.module.fruit.dal.dataobject.label;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 标签模板 DO（BE-8.2）
 */
@TableName("fruit_label_template")
@KeySequence("fruit_label_template_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitLabelTemplateDO extends BaseDO {

    @TableId
    private Long id;
    private String templateName;
    private String templateCode;
    /** 绑定单据类型（RAW_RECEIPT / PRODUCTION_RECORD / ...，空表示通用模板） */
    private String bizType;
    private BigDecimal sizeWidth;
    private BigDecimal sizeHeight;
    private String printerType;
    private Integer currentVersion;
    private String status;
    private String remark;

}
