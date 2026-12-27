package cn.iocoder.yudao.module.fruit.service.print;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.print.vo.*;

import java.util.List;

/**
 * 标签打印任务与快照服务接口（BE-8.3）
 */
public interface FruitPrintJobService {

    FruitPrintJobRespVO createPrintJob(FruitPrintJobCreateReqVO createReqVO);

    List<FruitPrintJobRespVO> batchCreatePrintJobs(FruitPrintJobBatchCreateReqVO batchReqVO);

    /** 创建待打印任务（进入当前任务列表，暂不冻结快照、不触发打印） */
    List<FruitPrintJobRespVO> createDraftPrintJobs(FruitPrintJobDraftBatchCreateReqVO batchReqVO);

    /** 修改待打印任务：份数、表单与页面数据 */
    FruitPrintJobRespVO updatePrintJob(FruitPrintJobUpdateReqVO updateReqVO);

    /** 执行待打印任务：保存最终值 → 冻结快照 → 调用打印适配器 */
    FruitPrintJobRespVO executePrintJob(FruitPrintJobExecuteReqVO executeReqVO);

    /** 删除待打印任务（已打印任务不可删除，保证历史快照不被改写） */
    void deletePrintJob(Long id);

    PageResult<FruitPrintJobRespVO> getPrintJobPage(FruitPrintJobPageReqVO pageReqVO);

    FruitPrintJobRespVO getPrintJob(Long id);

    PageResult<FruitPrintRecordRespVO> getPrintRecordPage(FruitPrintRecordPageReqVO pageReqVO);

    FruitPrintRecordRespVO getPrintRecord(Long id);

}
