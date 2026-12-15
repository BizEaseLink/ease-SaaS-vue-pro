package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.inbound.ProductInboundSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.inbound.ProductInboundDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 成品入库单 Service 接口
 *
 * @author backend-dev
 */
public interface ProductInboundService {

    /**
     * 创建成品入库单（草稿）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createInbound(@Valid ProductInboundSaveReqVO createReqVO);

    /**
     * 更新成品入库单（仅草稿可改）
     *
     * @param updateReqVO 更新信息
     */
    void updateInbound(@Valid ProductInboundSaveReqVO updateReqVO);

    /**
     * 删除成品入库单（仅草稿可删）
     *
     * @param id 编号
     */
    void deleteInbound(Long id);

    /**
     * 批量删除成品入库单（仅草稿可删）
     *
     * @param ids 编号列表
     */
    void deleteInboundList(List<Long> ids);

    /**
     * 获得成品入库单（含明细）
     *
     * @param id 编号
     * @return 成品入库单
     */
    ProductInboundDO getInbound(Long id);

    /**
     * 获得成品入库单分页
     *
     * @param pageReqVO 分页查询
     * @return 分页
     */
    PageResult<ProductInboundDO> getInboundPage(ProductInboundPageReqVO pageReqVO);

    /**
     * 确认成品入库单：条件 UPDATE 乐观并发（DRAFT→CONFIRMED），
     * 调 InventoryService.change(IN) 写余额+流水（批次累计3 自动算出）
     *
     * @param id 编号
     */
    void confirmInbound(Long id);

    /**
     * 反确认成品入库单：仅 CONFIRMED 可反确认，条件 UPDATE，
     * 调 InventoryService.change(ADJUST 负数) 冲回余额（统一口径）
     *
     * @param id 编号
     * @param cancelReason 反确认原因
     */
    void cancelInbound(Long id, String cancelReason);

}
