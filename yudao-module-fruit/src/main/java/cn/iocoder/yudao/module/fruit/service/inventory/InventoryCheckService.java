package cn.iocoder.yudao.module.fruit.service.inventory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check.InventoryCheckPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.inventory.vo.check.InventoryCheckSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.inventory.check.InventoryCheckDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 库存盘点单 Service 接口
 *
 * @author backend-dev
 */
public interface InventoryCheckService {

    /**
     * 创建库存盘点单（草稿）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCheck(@Valid InventoryCheckSaveReqVO createReqVO);

    /**
     * 更新库存盘点单（仅草稿可改）
     *
     * @param updateReqVO 更新信息
     */
    void updateCheck(@Valid InventoryCheckSaveReqVO updateReqVO);

    /**
     * 删除库存盘点单（仅草稿可删）
     *
     * @param id 编号
     */
    void deleteCheck(Long id);

    /**
     * 批量删除库存盘点单（仅草稿可删）
     *
     * @param ids 编号列表
     */
    void deleteCheckList(List<Long> ids);

    /**
     * 获得库存盘点单（含明细）
     *
     * @param id 编号
     * @return 库存盘点单
     */
    InventoryCheckDO getCheck(Long id);

    /**
     * 获得库存盘点单分页
     *
     * @param pageReqVO 分页查询
     * @return 分页
     */
    PageResult<InventoryCheckDO> getCheckPage(InventoryCheckPageReqVO pageReqVO);

    /**
     * 确认库存盘点单：条件 UPDATE 乐观并发（DRAFT→CONFIRMED），
     * 快照系统账面数量 system_quantity，计算差异 diff = 实盘 − 账面，
     * 同事务对差异≠0 的明细调用 change(ADJUST, diff) 调整库存（INV-9）
     *
     * @param id 编号
     */
    void confirmCheck(Long id);

    /**
     * 反确认库存盘点单：仅 CONFIRMED 可反确认，条件 UPDATE，
     * 同事务按差异反向 ADJUST 冲回（与 BE-5.2/5.3/5.4 cancel 统一口径）
     *
     * @param id 编号
     * @param cancelReason 反确认原因
     */
    void cancelCheck(Long id, String cancelReason);

}
