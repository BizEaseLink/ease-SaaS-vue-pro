package cn.iocoder.yudao.module.fruit.service.label;

import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateMetaUpdateReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateVersionDO;
import cn.iocoder.yudao.module.fruit.dal.mysql.label.FruitLabelTemplateMapper;
import cn.iocoder.yudao.module.fruit.dal.mysql.label.FruitLabelTemplateVersionMapper;
import cn.iocoder.yudao.module.fruit.service.coderule.CodeRuleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.LABEL_TEMPLATE_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.fruit.enums.ErrorCodeConstants.LABEL_TEMPLATE_JSON_INVALID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 标签模板服务单测（BE-8.2）：版本递增、D13 编码冲突、历史版本不可变
 */
@ExtendWith(MockitoExtension.class)
class FruitLabelTemplateServiceImplTest {

    @InjectMocks
    private FruitLabelTemplateServiceImpl templateService;

    @Mock
    private FruitLabelTemplateMapper templateMapper;
    @Mock
    private FruitLabelTemplateVersionMapper versionMapper;
    @Mock
    private CodeRuleService codeRuleService;

    private static final String JSON_V1 = "{\"width\":80,\"height\":90,\"elements\":["
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"productName\"}]}";
    private static final String JSON_V2 = "{\"width\":80,\"height\":90,\"elements\":["
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"batchNo\"}]}";
    private static final String JSON_RECEIPT = "{\"width\":80,\"height\":90,\"elements\":["
            + "{\"type\":\"TEXT\",\"x\":5,\"y\":5,\"w\":40,\"h\":10,\"field\":\"receiptNo\"}]}";

    @Test
    void testCreate_writesInitialVersion() {
        FruitLabelTemplateSaveReqVO req = new FruitLabelTemplateSaveReqVO();
        req.setTemplateName("成品标签");
        req.setTemplateCode("LABEL-FINISHED");
        req.setTemplateJson(JSON_V1);
        when(templateMapper.selectByCodeIncludeDeleted("LABEL-FINISHED")).thenReturn(null);
        when(templateMapper.insert(any(FruitLabelTemplateDO.class))).thenAnswer(inv -> {
            FruitLabelTemplateDO saved = inv.getArgument(0);
            saved.setId(100L);
            return 1;
        });

        Long id = templateService.createLabelTemplate(req);

        assertEquals(100L, id);
        org.mockito.ArgumentCaptor<FruitLabelTemplateDO> templateCaptor =
                org.mockito.ArgumentCaptor.forClass(FruitLabelTemplateDO.class);
        verify(templateMapper).insert(templateCaptor.capture());
        assertEquals(1, templateCaptor.getValue().getCurrentVersion());
        assertEquals(0, new BigDecimal("80.00").compareTo(templateCaptor.getValue().getSizeWidth()));
        assertEquals("ENABLED", templateCaptor.getValue().getStatus());
        org.mockito.ArgumentCaptor<FruitLabelTemplateVersionDO> versionCaptor =
                org.mockito.ArgumentCaptor.forClass(FruitLabelTemplateVersionDO.class);
        verify(versionMapper).insert(versionCaptor.capture());
        assertEquals(JSON_V1, versionCaptor.getValue().getTemplateJson());
        assertEquals(1, versionCaptor.getValue().getVersion());
    }

    @Test
    void testCreate_rejectsDuplicateCodeIncludeDeleted() {
        FruitLabelTemplateSaveReqVO req = new FruitLabelTemplateSaveReqVO();
        req.setTemplateName("成品标签");
        req.setTemplateCode("LABEL-FINISHED");
        req.setTemplateJson(JSON_V1);
        when(templateMapper.selectByCodeIncludeDeleted("LABEL-FINISHED"))
                .thenReturn(FruitLabelTemplateDO.builder().id(99L).build());

        ServiceException ex = assertThrows(ServiceException.class, () -> templateService.createLabelTemplate(req));
        assertEquals(LABEL_TEMPLATE_CODE_DUPLICATE.getCode(), ex.getCode());
        verify(templateMapper, never()).insert(any(FruitLabelTemplateDO.class));
    }

    @Test
    void testCreate_rejectsInvalidJson() {
        FruitLabelTemplateSaveReqVO req = new FruitLabelTemplateSaveReqVO();
        req.setTemplateName("成品标签");
        req.setTemplateCode("LABEL-FINISHED");
        req.setTemplateJson("{\"width\":999,\"height\":90,\"elements\":[]}");

        ServiceException ex = assertThrows(ServiceException.class, () -> templateService.createLabelTemplate(req));
        assertEquals(LABEL_TEMPLATE_JSON_INVALID.getCode(), ex.getCode());
        verifyNoInteractions(templateMapper);
    }

    @Test
    void testUpdate_jsonChanged_createsNewVersionAndKeepsHistory() {
        FruitLabelTemplateDO existing = FruitLabelTemplateDO.builder()
                .id(100L).templateCode("LABEL-FINISHED").currentVersion(2).status("ENABLED").build();
        when(templateMapper.selectById(100L)).thenReturn(existing);
        when(templateMapper.selectByCodeIncludeDeleted("LABEL-FINISHED")).thenReturn(existing);
        when(versionMapper.selectByTemplateIdAndVersion(100L, 2))
                .thenReturn(FruitLabelTemplateVersionDO.builder().id(20L).templateId(100L).version(2).templateJson(JSON_V1).build());

        FruitLabelTemplateSaveReqVO req = new FruitLabelTemplateSaveReqVO();
        req.setId(100L);
        req.setTemplateName("成品标签");
        req.setTemplateCode("LABEL-FINISHED");
        req.setTemplateJson(JSON_V2);
        req.setChangeLog("改为绑定批次号");
        templateService.updateLabelTemplate(req);

        org.mockito.ArgumentCaptor<FruitLabelTemplateVersionDO> versionCaptor =
                org.mockito.ArgumentCaptor.forClass(FruitLabelTemplateVersionDO.class);
        verify(versionMapper).insert(versionCaptor.capture());
        assertEquals(3, versionCaptor.getValue().getVersion());
        assertEquals(JSON_V2, versionCaptor.getValue().getTemplateJson());
        verify(templateMapper, times(2)).updateById(any(FruitLabelTemplateDO.class));
    }

    @Test
    void testUpdate_sameJson_doesNotCreateVersion() {
        FruitLabelTemplateDO existing = FruitLabelTemplateDO.builder()
                .id(100L).templateCode("LABEL-FINISHED").currentVersion(1).status("ENABLED").build();
        when(templateMapper.selectById(100L)).thenReturn(existing);
        when(templateMapper.selectByCodeIncludeDeleted("LABEL-FINISHED")).thenReturn(existing);
        when(versionMapper.selectByTemplateIdAndVersion(100L, 1))
                .thenReturn(FruitLabelTemplateVersionDO.builder().templateJson(JSON_V1).build());

        FruitLabelTemplateSaveReqVO req = new FruitLabelTemplateSaveReqVO();
        req.setId(100L);
        req.setTemplateName("成品标签新名");
        req.setTemplateCode("LABEL-FINISHED");
        req.setTemplateJson(JSON_V1);
        templateService.updateLabelTemplate(req);

        verify(versionMapper, never()).insert(any(FruitLabelTemplateVersionDO.class));
        verify(templateMapper, times(1)).updateById(any(FruitLabelTemplateDO.class));
    }

    @Test
    void testCreate_blankCode_generatedByCodeRule() {
        FruitLabelTemplateSaveReqVO req = new FruitLabelTemplateSaveReqVO();
        req.setTemplateName("规则编码标签");
        req.setTemplateJson(JSON_V1);
        when(codeRuleService.createCodeUnique(eq("LABEL_TEMPLATE"), any())).thenAnswer(inv -> {
            java.util.function.Consumer<String> check = inv.getArgument(1);
            check.accept("LT20260001");
            return "LT20260001";
        });
        when(templateMapper.selectByCodeIncludeDeleted("LT20260001")).thenReturn(null);
        when(templateMapper.insert(any(FruitLabelTemplateDO.class))).thenAnswer(inv -> {
            FruitLabelTemplateDO saved = inv.getArgument(0);
            saved.setId(101L);
            return 1;
        });

        assertEquals(101L, templateService.createLabelTemplate(req));
        assertEquals("LT20260001", req.getTemplateCode());
        org.mockito.ArgumentCaptor<FruitLabelTemplateDO> captor =
                org.mockito.ArgumentCaptor.forClass(FruitLabelTemplateDO.class);
        verify(templateMapper).insert(captor.capture());
        assertEquals("LT20260001", captor.getValue().getTemplateCode());
    }

    @Test
    void testUpdate_blankCode_keepsExistingCode() {
        FruitLabelTemplateDO existing = FruitLabelTemplateDO.builder()
                .id(100L).templateCode("LT20260001").currentVersion(1).status("ENABLED").build();
        when(templateMapper.selectById(100L)).thenReturn(existing);
        when(templateMapper.selectByCodeIncludeDeleted("LT20260001")).thenReturn(existing);
        when(versionMapper.selectByTemplateIdAndVersion(100L, 1))
                .thenReturn(FruitLabelTemplateVersionDO.builder().templateJson(JSON_V1).build());

        FruitLabelTemplateSaveReqVO req = new FruitLabelTemplateSaveReqVO();
        req.setId(100L);
        req.setTemplateName("改名不改进码");
        req.setTemplateJson(JSON_V1);
        templateService.updateLabelTemplate(req);

        org.mockito.ArgumentCaptor<FruitLabelTemplateDO> captor =
                org.mockito.ArgumentCaptor.forClass(FruitLabelTemplateDO.class);
        verify(templateMapper).updateById(captor.capture());
        assertEquals("LT20260001", captor.getValue().getTemplateCode());
        verifyNoInteractions(codeRuleService);
    }

    @Test
    void testUpdateMeta_inlineEditDoesNotCreateVersion() {
        FruitLabelTemplateDO existing = FruitLabelTemplateDO.builder()
                .id(100L).templateName("旧名").templateCode("LT20260001")
                .bizType("RAW_RECEIPT").status("ENABLED").currentVersion(1).build();
        when(templateMapper.selectById(100L)).thenReturn(existing);
        when(templateMapper.selectByCodeIncludeDeleted("LT20260001")).thenReturn(existing);

        FruitLabelTemplateMetaUpdateReqVO req = new FruitLabelTemplateMetaUpdateReqVO();
        req.setId(100L);
        req.setTemplateName("新名");
        req.setStatus("DISABLED");
        req.setRemark("列表直接改");
        templateService.updateLabelTemplateMeta(req);

        org.mockito.ArgumentCaptor<FruitLabelTemplateDO> captor =
                org.mockito.ArgumentCaptor.forClass(FruitLabelTemplateDO.class);
        verify(templateMapper).updateById(captor.capture());
        assertEquals("新名", captor.getValue().getTemplateName());
        assertEquals("LT20260001", captor.getValue().getTemplateCode());
        assertEquals("DISABLED", captor.getValue().getStatus());
        assertEquals("RAW_RECEIPT", captor.getValue().getBizType());
        verifyNoInteractions(versionMapper, codeRuleService);
    }

    @Test
    void testUpdateMeta_rejectsBizTypeWhenJsonContainsForeignField() {
        FruitLabelTemplateDO existing = FruitLabelTemplateDO.builder()
                .id(100L).templateName("验收标签").templateCode("LT20260001")
                .bizType("RAW_RECEIPT").status("ENABLED").currentVersion(1).build();
        when(templateMapper.selectById(100L)).thenReturn(existing);
        when(templateMapper.selectByCodeIncludeDeleted("LT20260001")).thenReturn(existing);
        when(versionMapper.selectByTemplateIdAndVersion(100L, 1))
                .thenReturn(FruitLabelTemplateVersionDO.builder().templateJson(JSON_RECEIPT).build());

        FruitLabelTemplateMetaUpdateReqVO req = new FruitLabelTemplateMetaUpdateReqVO();
        req.setId(100L);
        req.setTemplateName("验收标签");
        req.setBizType("SALES_ORDER");
        ServiceException ex = assertThrows(ServiceException.class, () -> templateService.updateLabelTemplateMeta(req));
        assertEquals(LABEL_TEMPLATE_JSON_INVALID.getCode(), ex.getCode());
        verify(templateMapper, never()).updateById(any(FruitLabelTemplateDO.class));
    }

    @Test
    void testGetVersionSnapshot_historicalVersionUnchanged() {
        when(versionMapper.selectByTemplateIdAndVersion(100L, 1))
                .thenReturn(FruitLabelTemplateVersionDO.builder().templateId(100L).version(1).templateJson(JSON_V1).build());

        assertEquals(JSON_V1, templateService.getVersionSnapshot(100L, 1).getTemplateJson());
    }

}
