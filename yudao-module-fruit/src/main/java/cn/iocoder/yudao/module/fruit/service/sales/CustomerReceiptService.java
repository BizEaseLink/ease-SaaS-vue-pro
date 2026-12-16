package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.CustomerReceiptPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.CustomerReceiptSaveReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.receipt.ReceiptAllocateReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.sales.CustomerReceiptDO;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 客户收款单 Service 接口
 *
 * @author backend-dev
 */
public interface CustomerReceiptService {

    Long createReceipt(@Valid CustomerReceiptSaveReqVO createReqVO);

    void updateReceipt(@Valid CustomerReceiptSaveReqVO updateReqVO);

    void deleteReceipt(Long id);

    void deleteReceiptList(List<Long> ids);

    CustomerReceiptDO getReceipt(Long id);

    PageResult<CustomerReceiptDO> getReceiptPage(CustomerReceiptPageReqVO pageReqVO);

    void confirmReceipt(Long id);

    void cancelReceipt(Long id, String cancelReason);

    /** 手工核销：一笔收款核销多单应收 */
    void allocate(@Valid ReceiptAllocateReqVO reqVO);

    /** 自动分配：按最早应收优先，返回分配方案（不落库，供前端确认后保存） */
    Map<Long, java.math.BigDecimal> autoAllocate(Long receiptId);

}
