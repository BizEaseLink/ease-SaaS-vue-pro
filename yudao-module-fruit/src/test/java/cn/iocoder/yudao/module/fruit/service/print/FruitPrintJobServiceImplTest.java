package cn.iocoder.yudao.module.fruit.service.print;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobCreateReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobDraftBatchCreateReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobDraftCreateReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobExecuteReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobUpdateReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateVersionDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.print.FruitPrintJobDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.print.FruitPrintRecordDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.print.FruitPrintJobMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.print.FruitPrintRecordMapper;
import cn.iocoder.yudao.module.fruit.service.label.FruitLabelTemplateService;
import cn.iocoder.yudao.module.fruit.service.print.adapter.LabelPrintAdapter;
import cn.iocoder.yudao.module.fruit.service.print.adapter.PrintAdapterFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PRINT_JOB_COUNT_INVALID;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PRINT_JOB_NOT_EDITABLE;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PRINT_JOB_TEMPLATE_BIZ_TYPE_MISMATCH;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PRINT_JOB_TEMPLATE_DISABLED;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.*;

/**
 * 标签打印任务与快照单测（BE-8.3）：冻结快照、动态字段注入、参数校验
 */
@ExtendWith(MockitoExtension.class)
class FruitPrintJobServiceImplTest {

    @InjectMocks
    private FruitPrintJobServiceImpl printJobService;

    @Mock
    private FruitPrintJobMapper printJobMapper;
    @Mock
    private FruitPrintRecordMapper printRecordMapper;
    @Mock
    private FruitLabelTemplateService templateService;
    @Mock
    private PrintAdapterFactory printAdapterFactory;
    @Mock
    private LabelPrintAdapter printAdapter;

    private static final String JSON_V1 = "{\"width\":80,\"height\":90,\"elements\":["
            + "{\"id\":\"el_fixed\",\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"text\":\"固定公司\"},"
            + "{\"id\":\"el_dyn\",\"type\":\"TEXT\",\"x\":5,\"y\":20,\"w\":40,\"h\":10,\"field\":\"productName\"}]}";

    @Test
    void testCreatePrintJob_freezesTemplateSnapshotAndInjectsData() {
        FruitLabelTemplateRespVO template = new FruitLabelTemplateRespVO();
        template.setId(7L);
        template.setStatus("ENABLED");
        template.setCurrentVersion(1);
        when(templateService.getLabelTemplate(7L)).thenReturn(template);
        when(templateService.getVersionSnapshot(7L, 1)).thenReturn(FruitLabelTemplateVersionDO.builder()
                .templateId(7L).version(1).templateJson(JSON_V1).build());
        when(printAdapterFactory.getAdapter()).thenReturn(printAdapter);
        when(printAdapter.getType()).thenReturn("BROWSER");
        when(printJobMapper.insert(any(FruitPrintJobDO.class))).thenAnswer(inv -> {
            FruitPrintJobDO job = inv.getArgument(0);
            job.setId(500L);
            return 1;
        });

        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干草莓");
        FruitPrintJobCreateReqVO req = new FruitPrintJobCreateReqVO();
        req.setTemplateId(7L);
        req.setBizId(1001L);
        req.setPrintCount(3);
        req.setData(data);

        assertEquals(500L, printJobService.createPrintJob(req).getId());

        ArgumentCaptor<FruitPrintRecordDO> recordCaptor = ArgumentCaptor.forClass(FruitPrintRecordDO.class);
        verify(printRecordMapper).insert(recordCaptor.capture());
        FruitPrintRecordDO record = recordCaptor.getValue();
        assertEquals(JSON_V1, record.getTemplateSnapshot());
        assertTrue(record.getDataSnapshot().contains("冻干草莓"));
        assertEquals(3, record.getPrintCount());
        verify(printAdapter).print(eq(JSON_V1), anyString(), eq(3));
    }

    @Test
    void testCreatePrintJob_disabledTemplateRejected() {
        FruitLabelTemplateRespVO template = new FruitLabelTemplateRespVO();
        template.setId(7L);
        template.setStatus("DISABLED");
        when(templateService.getLabelTemplate(7L)).thenReturn(template);

        FruitPrintJobCreateReqVO req = new FruitPrintJobCreateReqVO();
        req.setTemplateId(7L);
        ServiceException ex = assertThrows(ServiceException.class, () -> printJobService.createPrintJob(req));
        assertEquals(PRINT_JOB_TEMPLATE_DISABLED.getCode(), ex.getCode());
        verifyNoInteractions(printJobMapper, printRecordMapper);
    }

    @Test
    void testCreatePrintJob_bizTypeMismatchRejected() {
        FruitLabelTemplateRespVO template = new FruitLabelTemplateRespVO();
        template.setId(7L);
        template.setStatus("ENABLED");
        template.setBizType("RAW_RECEIPT");
        when(templateService.getLabelTemplate(7L)).thenReturn(template);

        FruitPrintJobCreateReqVO req = new FruitPrintJobCreateReqVO();
        req.setTemplateId(7L);
        req.setBizType("SALES_ORDER");
        ServiceException ex = assertThrows(ServiceException.class, () -> printJobService.createPrintJob(req));
        assertEquals(PRINT_JOB_TEMPLATE_BIZ_TYPE_MISMATCH.getCode(), ex.getCode());
        verifyNoInteractions(printJobMapper, printRecordMapper);
    }

    @Test
    void testCreatePrintJob_invalidPrintCountRejected() {
        FruitPrintJobCreateReqVO req = new FruitPrintJobCreateReqVO();
        req.setTemplateId(7L);
        req.setPrintCount(0);
        ServiceException ex = assertThrows(ServiceException.class, () -> printJobService.createPrintJob(req));
        assertEquals(PRINT_JOB_COUNT_INVALID.getCode(), ex.getCode());
    }

    private FruitLabelTemplateRespVO mockEnabledTemplate() {
        FruitLabelTemplateRespVO template = new FruitLabelTemplateRespVO();
        template.setId(7L);
        template.setStatus("ENABLED");
        template.setCurrentVersion(1);
        when(templateService.getLabelTemplate(7L)).thenReturn(template);
        when(templateService.getVersionSnapshot(7L, 1)).thenReturn(FruitLabelTemplateVersionDO.builder()
                .templateId(7L).version(1).templateJson(JSON_V1).build());
        return template;
    }

    @Test
    void testDraftCreate_update_executeAndFreezeSnapshot() {
        mockEnabledTemplate();
        when(printAdapterFactory.getAdapter(nullable(String.class))).thenReturn(printAdapter);
        when(printAdapter.getType()).thenReturn("BROWSER");
        when(printJobMapper.insert(any(FruitPrintJobDO.class))).thenAnswer(inv -> {
            FruitPrintJobDO job = inv.getArgument(0);
            job.setId(600L);
            return 1;
        });

        Map<String, Object> data = new HashMap<>();
        data.put("productName", "冻干草莓");
        FruitPrintJobDraftCreateReqVO item = new FruitPrintJobDraftCreateReqVO();
        item.setTemplateId(7L);
        item.setBizType("RAW_RECEIPT");
        item.setBizId(1001L);
        item.setLabelTitle("验收单 #1001 · 明细 1");
        item.setPrintCount(2);
        item.setData(data);
        FruitPrintJobDraftBatchCreateReqVO batch = new FruitPrintJobDraftBatchCreateReqVO();
        batch.setItems(Collections.singletonList(item));

        assertEquals(600L, printJobService.createDraftPrintJobs(batch).get(0).getId().longValue());
        verifyNoInteractions(printRecordMapper, printAdapter);

        FruitPrintJobDO pending = FruitPrintJobDO.builder().id(600L).bizType("RAW_RECEIPT").bizId(1001L)
                .templateId(7L).templateVersion(1).printCount(2)
                .dataJson("{\"productName\":\"冻干草莓\"}").status("PENDING").build();
        when(printJobMapper.selectById(600L)).thenReturn(pending);

        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("productName", "冻干蓝莓");
        updatedData.put("el_fixed", "改后公司");
        FruitPrintJobUpdateReqVO updateReq = new FruitPrintJobUpdateReqVO();
        updateReq.setId(600L);
        updateReq.setPrintCount(5);
        updateReq.setData(updatedData);
        assertEquals(5, printJobService.updatePrintJob(updateReq).getPrintCount());
        assertTrue(printJobService.getPrintJob(600L).getDataJson().contains("冻干蓝莓"));

        FruitPrintJobExecuteReqVO executeReq = new FruitPrintJobExecuteReqVO();
        executeReq.setId(600L);
        assertEquals("SUCCESS", printJobService.executePrintJob(executeReq).getStatus());

        ArgumentCaptor<FruitPrintRecordDO> recordCaptor = ArgumentCaptor.forClass(FruitPrintRecordDO.class);
        verify(printRecordMapper).insert(recordCaptor.capture());
        FruitPrintRecordDO record = recordCaptor.getValue();
        assertEquals(JSON_V1, record.getTemplateSnapshot());
        assertTrue(record.getDataSnapshot().contains("冻干蓝莓"));
        assertTrue(record.getDataSnapshot().contains("改后公司"));
        assertEquals(5, record.getPrintCount());
        verify(printAdapter).print(eq(JSON_V1), anyString(), eq(5));

        // 已打印任务不可再改/删除
        ServiceException ex = assertThrows(ServiceException.class,
                () -> printJobService.updatePrintJob(updateReq));
        assertEquals(PRINT_JOB_NOT_EDITABLE.getCode(), ex.getCode());
        assertThrows(ServiceException.class, () -> printJobService.deletePrintJob(600L));
    }

    @Test
    void testExecutePrintJob_bluetoothSettingsRecorded() {
        mockEnabledTemplate();
        when(printAdapterFactory.getAdapter("BLUETOOTH")).thenReturn(printAdapter);
        when(printAdapter.getType()).thenReturn("BLUETOOTH");
        FruitPrintJobDO pending = FruitPrintJobDO.builder().id(601L).bizType("RAW_RECEIPT").bizId(1002L)
                .templateId(7L).templateVersion(1).printCount(3)
                .dataJson("{\"productName\":\"冻干草莓\"}").status("PENDING").build();
        when(printJobMapper.selectById(601L)).thenReturn(pending);

        FruitPrintJobExecuteReqVO executeReq = new FruitPrintJobExecuteReqVO();
        executeReq.setId(601L);
        executeReq.setAdapterType("BLUETOOTH");
        executeReq.setDpi("300");
        executeReq.setCommand("TSPL");
        executeReq.setDeviceName("便携标签机 A");
        FruitPrintJobRespVO job = printJobService.executePrintJob(executeReq);
        assertEquals("BLUETOOTH", job.getAdapterType());
        assertEquals("300", job.getPrintDpi());
        assertEquals("TSPL", job.getPrintCommand());
        assertEquals("便携标签机 A", job.getDeviceName());

        ArgumentCaptor<FruitPrintRecordDO> recordCaptor = ArgumentCaptor.forClass(FruitPrintRecordDO.class);
        verify(printRecordMapper).insert(recordCaptor.capture());
        FruitPrintRecordDO record = recordCaptor.getValue();
        assertEquals("BLUETOOTH", record.getAdapterType());
        assertEquals("300", record.getPrintDpi());
        assertEquals("TSPL", record.getPrintCommand());
        assertEquals("便携标签机 A", record.getDeviceName());
        verify(printAdapter).print(eq(JSON_V1), anyString(), eq(3));
    }

}
