package cn.iocoder.yudao.module.fruit.service.print;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.FruitPrintJobCreateReqVO;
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
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.PRINT_JOB_TEMPLATE_DISABLED;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"productName\"}]}";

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
    void testCreatePrintJob_invalidPrintCountRejected() {
        FruitPrintJobCreateReqVO req = new FruitPrintJobCreateReqVO();
        req.setTemplateId(7L);
        req.setPrintCount(0);
        ServiceException ex = assertThrows(ServiceException.class, () -> printJobService.createPrintJob(req));
        assertEquals(PRINT_JOB_COUNT_INVALID.getCode(), ex.getCode());
    }

}
