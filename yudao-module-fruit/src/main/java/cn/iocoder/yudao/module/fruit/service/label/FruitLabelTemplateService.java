package cn.iocoder.yudao.module.fruit.service.label;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateMetaUpdateReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplatePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.label.vo.FruitLabelTemplateVersionRespVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.label.FruitLabelTemplateVersionDO;

import java.util.List;

/**
 * 标签模板与版本服务接口（BE-8.2）
 */
public interface FruitLabelTemplateService {

    Long createLabelTemplate(FruitLabelTemplateSaveReqVO createReqVO);

    void updateLabelTemplate(FruitLabelTemplateSaveReqVO updateReqVO);

    /** 一级列表内联编辑基础信息，不生成新版本 */
    void updateLabelTemplateMeta(FruitLabelTemplateMetaUpdateReqVO updateReqVO);

    Long copyLabelTemplate(Long sourceId, String templateName, String templateCode);

    void updateLabelTemplateStatus(Long id, String status);

    void deleteLabelTemplate(Long id);

    FruitLabelTemplateRespVO getLabelTemplate(Long id);

    PageResult<FruitLabelTemplateRespVO> getLabelTemplatePage(FruitLabelTemplatePageReqVO pageReqVO);

    List<FruitLabelTemplateVersionRespVO> getVersionList(Long templateId);

    FruitLabelTemplateVersionRespVO getVersion(Long id);

    /**
     * 获取模板版本快照（供 BE-8.3 打印时冻结模板 JSON，INV-9）
     */
    FruitLabelTemplateVersionDO getVersionSnapshot(Long templateId, Integer version);

    /**
     * 获取当前版本模板 JSON
     */
    String getCurrentTemplateJson(Long templateId);

}
