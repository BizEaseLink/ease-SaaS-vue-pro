package cn.iocoder.yudao.module.fruit.service.word;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.word.vo.FruitWordReportRecordRespVO;

/**
 * Word 报告生成记录服务（数据结构快照）
 */
public interface FruitWordReportRecordService {

    /**
     * 保存一条生成记录（含参数与渲染数据快照）
     *
     * @return 记录编号
     */
    Long saveRecord(String reportType, String bizNo, String title, Long customerId, String customerName,
                    Object params, Object data);

    PageResult<FruitWordReportRecordRespVO> getRecordPage(FruitWordReportRecordPageReqVO reqVO);

    /** 获取记录详情（含完整 dataJson / paramsJson） */
    FruitWordReportRecordRespVO getRecord(Long id);

    void deleteRecord(Long id);

}
