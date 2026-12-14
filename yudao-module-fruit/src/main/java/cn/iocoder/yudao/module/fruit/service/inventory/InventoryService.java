package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryBalancePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryChangeReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.InventoryTransactionPageReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryBalanceDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.InventoryTransactionDO;

/**
 * 库存账本 Service
 *
 * @author backend-dev
 */
public interface InventoryService {

    /**
     * 库存变动：同事务写流水 + 更新余额（INV-5/6）
     *
     * @param reqVO 变动请求（quantity 正=入库、负=出库）
     * @return 变动后的余额行
     */
    InventoryBalanceDO change(InventoryChangeReqVO reqVO);

    /**
     * 只写流水、不写余额（原料专用，D18：原料无余额模型，余额由累计量相减得出）
     *
     * @param reqVO 变动请求（quantity 正=入库、负=出库）
     */
    void writeTransaction(InventoryChangeReqVO reqVO);

    /**
     * 余额查询（四维过滤）
     *
     * @param pageReqVO 分页查询
     * @return 余额分页
     */
    PageResult<InventoryBalanceDO> getBalancePage(InventoryBalancePageReqVO pageReqVO);

    /**
     * 流水查询
     *
     * @param pageReqVO 分页查询
     * @return 流水分页
     */
    PageResult<InventoryTransactionDO> getTransactionPage(InventoryTransactionPageReqVO pageReqVO);

    /**
     * 余额重建：删除全部余额行（物理删除），按 Σ流水 重新生成（inventory-ledger §6）
     *
     * @return 重建的余额行数量
     */
    int rebuildBalance();

}
