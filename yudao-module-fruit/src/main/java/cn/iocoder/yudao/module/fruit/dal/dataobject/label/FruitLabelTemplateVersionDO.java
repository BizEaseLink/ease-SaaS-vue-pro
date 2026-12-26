package cn.iocoder.yudao.module.fruit.dal.dataobject.label;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 标签模板版本 DO（BE-8.2）
 */
@TableName("fruit_label_template_version")
@KeySequence("fruit_label_template_version_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitLabelTemplateVersionDO extends BaseDO {

    @TableId
    private Long id;
    private Long templateId;
    private Integer version;
    private String templateJson;
    private String changeLog;
    private Long creatorId;

}
