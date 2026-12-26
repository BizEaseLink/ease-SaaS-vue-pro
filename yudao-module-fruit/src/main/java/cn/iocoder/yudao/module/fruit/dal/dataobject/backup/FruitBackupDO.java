package cn.iocoder.yudao.module.fruit.dal.dataobject.backup;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 数据备份记录 DO（BE-8.7）
 */
@TableName("fruit_backup_record")
@KeySequence("fruit_backup_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FruitBackupDO extends BaseDO {

    @TableId
    private Long id;
    private String backupNo;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String triggerType;
    private String status;
    private Integer durationMs;
    private String errorMessage;
    private String operator;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

}
