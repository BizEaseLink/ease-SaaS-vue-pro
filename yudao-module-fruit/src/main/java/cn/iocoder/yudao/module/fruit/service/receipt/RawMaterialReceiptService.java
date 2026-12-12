package cn.iocoder.yudao.module.fruit.service.receipt;

import java.util.*;
import javax.validation.*;
import cn.iocoder.yudao.module.fruit.controller.admin.receipt.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.receipt.RawMaterialReceiptDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

/**
 * 原料验收单 Service 接口
 *
 * @author backend-dev
 */
public interface RawMaterialReceiptService {

    /**
     * 创建原料验收单（草稿）
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createReceipt(@Valid RawMaterialReceiptSaveReqVO createReqVO);

    /**
     * 更新原料验收单（仅草稿可改）
     *
     * @param updateReqVO 更新信息
     */
    void updateReceipt(@Valid RawMaterialReceiptSaveReqVO updateReqVO);

    /**
     * 删除原料验收单（仅草稿可删）
     *
     * @param id 编号
     */
    void deleteReceipt(Long id);

    /**
     * 批量删除原料验收单
     *
     * @param ids 编号列表
     */
    void deleteReceiptList(List<Long> ids);

    /**
     * 获得原料验收单
     *
     * @param id 编号
     * @return 原料验收单
     */
    RawMaterialReceiptDO getReceipt(Long id);

    /**
     * 获得原料验收单分页
     *
     * @param pageReqVO 分页查询
     * @return 原料验收单分页
     */
    PageResult<RawMaterialReceiptDO> getReceiptPage(RawMaterialReceiptPageReqVO pageReqVO);

    /**
     * 确认验收单（DRAFT → CONFIRMED）：后端重算净重/金额，事务写原料入库流水+余额按批次累计
     *
     * @param id 编号
     */
    void confirmReceipt(Long id);

    /**
     * 反确认验收单（CONFIRMED → CANCELLED）：校验批次余额 ≥ 入库量，冲回流水+余额
     *
     * @param id 编号
     */
    void cancelReceipt(Long id);

}
