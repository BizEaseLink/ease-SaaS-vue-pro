package cn.iocoder.yudao.module.fruit.service.word;

import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.CustomerStatementRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.DeliveryNoteRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationProductOptionRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.QuotationSaveReqVO;

import java.util.List;
import java.util.Map;

/**
 * Word 单据报告服务接口（客户对账表 / 出货单 / 检验报告 / 报价单）
 */
public interface FruitWordReportService {

    /**
     * 按模板占位符填充生成 .docx 检验报告（内置或 fruit.word-report.template-path 指定模板）
     */
    byte[] generateInspectionReport(Map<String, Object> data);

    /**
     * 按用户上传的 .docx 模板填充生成检验报告
     */
    byte[] generateInspectionReportWithTemplate(byte[] templateBytes, Map<String, Object> data);

    /**
     * 返回检验报告模板可用占位符字段清单
     */
    List<String> getTemplateFields();

    /**
     * 查询客户对账表数据（含发货明细、退货折让、收款与应收汇总）
     */
    CustomerStatementRespVO getCustomerStatementData(CustomerStatementReqVO reqVO);

    /**
     * 生成客户对账表 .docx
     */
    byte[] generateCustomerStatement(CustomerStatementReqVO reqVO);

    /**
     * 查询出货单数据
     */
    DeliveryNoteRespVO getDeliveryNoteData(DeliveryNoteReqVO reqVO);

    /**
     * 生成出货单 .docx
     */
    byte[] generateDeliveryNote(DeliveryNoteReqVO reqVO);

    /**
     * 报价单可选成品产品（含规格/单位，供报价明细下拉选择）
     */
    List<QuotationProductOptionRespVO> getQuotationProductOptions();

    /**
     * 生成报价单 .docx
     */
    byte[] generateQuotation(QuotationSaveReqVO reqVO);

    /**
     * 按生成记录的数据结构快照重新生成 .docx（不新增记录）
     */
    byte[] generateFromRecord(Long recordId);

}
