package cn.iocoder.yudao.module.fruit.service.word;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordRespVO;

/**
 * Word 报告生成记录服务（数据结构快照）
 */
public interface FruitWordReportRecordService {

    /**
     * 幂等保存一条生成记录（按报告类型 + 业务单号去重，同一单据只记一次，冻结首次快照）
     *
     * @return 记录编号
     */
    Long saveRecord(String reportType, String bizNo, String title, Long customerId, String customerName,
                    Object params, Object data);

    /**
     * 幂等提交打印 / PDF 的生成记录（按 reportType + bizNo 去重）
     *
     * @return 是否新建记录（false 表示已有记录，复用且快照不变）
     */
    boolean submitRecord(String reportType, String bizNo, String title, Long customerId, String customerName,
                         String paramsJson, String dataJson);

    PageResult<FruitWordReportRecordRespVO> getRecordPage(FruitWordReportRecordPageReqVO reqVO);

    /** 获取记录详情（含完整 dataJson / paramsJson） */
    FruitWordReportRecordRespVO getRecord(Long id);

    void deleteRecord(Long id);

}
