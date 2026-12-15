package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer.InventoryTransferPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.transfer.InventoryTransferSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.transfer.InventoryTransferDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 库存调拨单 Service 接口
 *
 * @author backend-dev
 */
public interface InventoryTransferService {

    /**
     * 创建库存调拨单（草稿）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTransfer(@Valid InventoryTransferSaveReqVO createReqVO);

    /**
     * 更新库存调拨单（仅草稿可改）
     *
     * @param updateReqVO 更新信息
     */
    void updateTransfer(@Valid InventoryTransferSaveReqVO updateReqVO);

    /**
     * 删除库存调拨单（仅草稿可删）
     *
     * @param id 编号
     */
    void deleteTransfer(Long id);

    /**
     * 批量删除库存调拨单（仅草稿可删）
     *
     * @param ids 编号列表
     */
    void deleteTransferList(List<Long> ids);

    /**
     * 获得库存调拨单（含明细）
     *
     * @param id 编号
     * @return 库存调拨单
     */
    InventoryTransferDO getTransfer(Long id);

    /**
     * 获得库存调拨单分页
     *
     * @param pageReqVO 分页查询
     * @return 分页
     */
    PageResult<InventoryTransferDO> getTransferPage(InventoryTransferPageReqVO pageReqVO);

    /**
     * 确认库存调拨单：条件 UPDATE 乐观并发（DRAFT→CONFIRMED），
     * 同事务调出 change(TRANSFER_OUT) + 调入 change(TRANSFER_IN)（INV-7，不允许单边成功）
     *
     * @param id 编号
     */
    void confirmTransfer(Long id);

    /**
     * 反确认库存调拨单：仅 CONFIRMED 可反确认，条件 UPDATE，
     * 同事务冲回（调出 ADJUST 正数回补 + 调入 ADJUST 负数冲回，与 BE-5.2/5.3 cancel 统一口径）
     *
     * @param id 编号
     * @param cancelReason 反确认原因
     */
    void cancelTransfer(Long id, String cancelReason);

}
