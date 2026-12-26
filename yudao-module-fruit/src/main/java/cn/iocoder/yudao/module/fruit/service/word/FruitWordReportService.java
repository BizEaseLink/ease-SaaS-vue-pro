package cn.iocoder.yudao.module.fruit.service.word;

import java.util.List;
import java.util.Map;

/**
 * Word 检验报告服务接口（BE-8.4）
 */
public interface FruitWordReportService {

    /**
     * 按模板占位符填充生成 .docx 检验报告
     */
    byte[] generateInspectionReport(Map<String, Object> data);

    /**
     * 返回模板可用占位符字段清单
     */
    List<String> getTemplateFields();

}
