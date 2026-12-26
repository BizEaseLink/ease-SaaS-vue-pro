package cn.iocoder.yudao.module.fruit.service.backup;

import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.backup.FruitBackupDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.backup.FruitBackupMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BE-8.7 备份服务单元测试：未启用时不得执行外部脚本，须落 FAILED 记录。
 */
@ExtendWith(MockitoExtension.class)
public class FruitBackupServiceImplTest {

    @InjectMocks
    private FruitBackupServiceImpl backupService;

    @Mock
    private FruitBackupMapper backupMapper;

    @Test
    void testTriggerBackup_disabled_recordsFailure() {
        when(backupMapper.insert((FruitBackupDO) any())).thenReturn(1);

        FruitBackupRespVO resp = backupService.triggerBackup("MANUAL", "tester");

        assertEquals("FAILED", resp.getStatus());
        assertEquals("MANUAL", resp.getTriggerType());
        assertEquals("tester", resp.getOperator());
        assertTrue(resp.getBackupNo().startsWith("BK"));
        assertNotNull(resp.getStartTime());
        assertNotNull(resp.getEndTime());
        assertTrue(resp.getErrorMessage().contains("备份未启用"));
        verify(backupMapper).insert((FruitBackupDO) any());
    }
}
