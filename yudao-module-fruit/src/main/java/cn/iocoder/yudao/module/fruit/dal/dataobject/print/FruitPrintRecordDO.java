package cn.iocoder.yudao.module.fruit.dal.dataobject.print;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 打印记录快照 DO（BE-8.3）
 */
@TableName("fruit_print_record")
@KeySequence("fruit_print_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitPrintRecordDO extends BaseDO {

    @TableId
    private Long id;
    private Long printJobId;
    private String templateSnapshot;
    private String dataSnapshot;
    private Integer printCount;
    private String adapterType;
    private String printDpi;
    private String printCommand;
    private String deviceName;
    private LocalDateTime printTime;
    private String operator;

}
