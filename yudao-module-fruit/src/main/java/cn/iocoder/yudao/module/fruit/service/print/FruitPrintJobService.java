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

    PageResult<FruitPrintJobRespVO> getPrintJobPage(FruitPrintJobPageReqVO pageReqVO);

    FruitPrintJobRespVO getPrintJob(Long id);

    PageResult<FruitPrintRecordRespVO> getPrintRecordPage(FruitPrintRecordPageReqVO pageReqVO);

    FruitPrintRecordRespVO getPrintRecord(Long id);

}
