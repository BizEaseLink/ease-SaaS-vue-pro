package cn.iocoder.yudao.module.fruit.service.sales;

import cn.iocoder.yudao.module.fruit.controller.admin.sales.vo.claim.ClaimPaymentSaveReqVO;

import javax.validation.Valid;

/**
 * 索赔赔偿付款 Service 接口
 *
 * <p>赔偿付款独立记录，不冲减客户应收（INV-10）：不写 receipt_allocation、不改应收余额。
 *
 * @author backend-dev
 */
public interface ClaimPaymentService {

    Long createPayment(@Valid ClaimPaymentSaveReqVO createReqVO);

}
