package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundCandidateBatchReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundCandidateBatchRespVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.outbound.ProductOutboundSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.outbound.ProductOutboundDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 成品出库单 Service 接口
 *
 * @author backend-dev
 */
public interface ProductOutboundService {

    /**
     * 创建成品出库单（草稿）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createOutbound(@Valid ProductOutboundSaveReqVO createReqVO);

    /**
     * 更新成品出库单（仅草稿可改）
     *
     * @param updateReqVO 更新信息
     */
    void updateOutbound(@Valid ProductOutboundSaveReqVO updateReqVO);

    /**
     * 删除成品出库单（仅草稿可删）
     *
     * @param id 编号
     */
    void deleteOutbound(Long id);

    /**
     * 批量删除成品出库单（仅草稿可删）
     *
     * @param ids 编号列表
     */
    void deleteOutboundList(List<Long> ids);

    /**
     * 获得成品出库单（含明细）
     *
     * @param id 编号
     * @return 成品出库单
     */
    ProductOutboundDO getOutbound(Long id);

    /**
     * 获得成品出库单分页
     *
     * @param pageReqVO 分页查询
     * @return 分页
     */
    PageResult<ProductOutboundDO> getOutboundPage(ProductOutboundPageReqVO pageReqVO);

    /**
     * FIFO 候选批次查询（按产品入库时间升序，返回可用批次+余额，D25）
     *
     * @param reqVO 查询条件（productId 必填，warehouseId/locationId 可选）
     * @return 候选批次列表（最久批次在前）
     */
    List<ProductOutboundCandidateBatchRespVO> getCandidateBatches(ProductOutboundCandidateBatchReqVO reqVO);

    /**
     * 确认成品出库单：条件 UPDATE 乐观并发（DRAFT→CONFIRMED），
     * FIFO 解析实际出库批次（默认最久批次，明细可人工指定 batch_id 改选），
     * 逐明细调 InventoryService.change(OUT) 行锁防负库存（INV-6），同事务
     *
     * @param id 编号
     */
    void confirmOutbound(Long id);

    /**
     * 反确认成品出库单：仅 CONFIRMED 可反确认，条件 UPDATE，
     * 逐明细调 InventoryService.change(ADJUST 正数) 冲回余额（统一口径）
     *
     * @param id 编号
     * @param cancelReason 反确认原因
     */
    void cancelOutbound(Long id, String cancelReason);

}
