package cn.iocoder.yudao.module.fruit.dal.dataobject.print;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 打印任务 DO（BE-8.3）
 */
@TableName("fruit_print_job")
@KeySequence("fruit_print_job_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitPrintJobDO extends BaseDO {

    @TableId
    private Long id;
    private String bizType;
    private Long bizId;
    private String labelTitle;
    private Long templateId;
    private Integer templateVersion;
    private Integer printCount;
    private String dataJson;
    private String status;
    private String adapterType;
    private String printDpi;
    private String printCommand;
    private String deviceName;
    private LocalDateTime printTime;
    private String operator;

}
