package cn.iocoder.yudao.module.fruit.service.backup;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.backup.FruitBackupDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.backup.FruitBackupMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 数据备份服务实现（BE-8.7 / D41）
 *
 * 通过独立 shell 脚本执行 mysqldump，数据库凭据仅由部署环境变量提供（MYSQL_PWD），
 * 代码与配置中不含明文口令；备份结果（成功/失败）均落库留痕。
 *
 * @author team-lead
 */
@Service
@Validated
public class FruitBackupServiceImpl implements FruitBackupService {

    private static final DateTimeFormatter NO_TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Value("${fruit.backup.enabled:false}")
    private boolean backupEnabled;
    @Value("${fruit.backup.script-path:scripts/backup/mysql-backup.sh}")
    private String scriptPath;

    @Resource
    private FruitBackupMapper backupMapper;

    @Override
    public PageResult<FruitBackupRespVO> pageBackup(FruitBackupPageReqVO pageReqVO) {
        return BeanUtils.toBean(backupMapper.selectPage(pageReqVO), FruitBackupRespVO.class);
    }

    @Override
    public FruitBackupRespVO triggerBackup(String triggerType, String operator) {
        LocalDateTime startTime = LocalDateTime.now();
        String backupNo = "BK" + startTime.format(NO_TIME_FMT) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        FruitBackupDO record = new FruitBackupDO();
        record.setBackupNo(backupNo);
        record.setTriggerType(StrUtil.isBlank(triggerType) ? "MANUAL" : triggerType);
        record.setOperator(StrUtil.isBlank(operator) ? "system" : operator);
        record.setStartTime(startTime);

        if (!backupEnabled) {
            return saveFailure(record, "备份未启用：请配置 fruit.backup.enabled=true 及 DB_* / MYSQL_PWD 环境变量");
        }

        try {
            Process process = new ProcessBuilder("bash", scriptPath)
                    .redirectErrorStream(true)
                    .start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append('\n');
                }
            }
            boolean finished = process.waitFor(5, TimeUnit.MINUTES);
            if (!finished) {
                process.destroyForcibly();
                return saveFailure(record, "备份脚本执行超时（5 分钟）");
            }
            if (process.exitValue() != 0) {
                return saveFailure(record, extractMessage(output.toString(), "备份脚本执行失败"));
            }
            String successLine = findLine(output.toString(), "SUCCESS|");
            if (successLine == null) {
                return saveFailure(record, "备份脚本未返回成功标记");
            }
            String[] parts = successLine.split("\\|");
            record.setStatus("SUCCESS");

            // 字段顺序：SUCCESS|<文件名>|<字节数>|<耗时毫秒>
            record.setFileName(parts.length > 1 ? parts[1] : "未知文件名");
            record.setFilePath(System.getenv("BACKUP_DIR"));
            record.setFileSize(parts.length > 2 ? parseLongSafe(parts[2]) : 0L);
            record.setDurationMs(parts.length > 3 ? parseIntSafe(parts[3]) : 0);
            record.setEndTime(LocalDateTime.now());
            backupMapper.insert(record);
            return BeanUtils.toBean(record, FruitBackupRespVO.class);
        } catch (Exception e) {
            return saveFailure(record, "备份执行异常：" + e.getMessage());
        }
    }

    private FruitBackupRespVO saveFailure(FruitBackupDO record, String message) {
        record.setStatus("FAILED");
        record.setErrorMessage(message.length() > 1000 ? message.substring(0, 1000) : message);
        record.setEndTime(LocalDateTime.now());
        backupMapper.insert(record);
        return BeanUtils.toBean(record, FruitBackupRespVO.class);
    }

    private String findLine(String output, String prefix) {
        for (String line : output.split("\\r?\\n")) {
            if (line.startsWith(prefix)) {
                return line;
            }
        }
        return null;
    }

    private String extractMessage(String output, String fallback) {
        String failed = findLine(output, "FAILED|");
        if (failed != null) {
            return failed.substring("FAILED|".length());
        }
        return StrUtil.isBlank(output) ? fallback : output.trim().substring(0, Math.min(1000, output.trim().length()));
    }

    private Long parseLongSafe(String text) {
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private Integer parseIntSafe(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
