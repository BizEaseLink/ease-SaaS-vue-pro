package cn.iocoder.yudao.module.fruit.service.coderule;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRulePageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.coderule.vo.CodeRuleSaveReqVO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.coderule.CodeRuleDO;

import javax.validation.Valid;
import java.util.List;
import java.util.function.Consumer;

/**
 * 编码规则 Service 接口
 *
 * @author backend-dev
 */
public interface CodeRuleService {

    /**
     * 按规则生成一个编码（并发安全：行锁 + 事务；跨周期真正归 1）
     *
     * @param bizType 业务类型编码
     * @return 生成的编码
     */
    String createCode(String bizType);

    /**
     * 按规则生成一个编码（可覆盖前缀，如生产批次用品种码）
     *
     * @param bizType 业务类型编码
     * @param prefixOverride 前缀覆盖（空则用规则前缀）
     * @return 生成的编码
     */
    String createCode(String bizType, String prefixOverride);

    /**
     * 生成唯一编码：编码被占用（含已删行 D13 占用）时顺延取下一个，上限 20 次
     *
     * @param bizType 业务类型编码
     * @param occupancyCheck 占用检查（冲突时抛 ServiceException 指定重复类错误码）
     * @return 生成的未被占用编码
     */
    String createCodeUnique(String bizType, java.util.function.Consumer<String> occupancyCheck);

    /**
     * 生成唯一编码（可覆盖前缀，如生产批次用品种码）
     *
     * @param bizType 业务类型编码
     * @param prefixOverride 前缀覆盖（空则用规则前缀）
     * @param occupancyCheck 占用检查（冲突时抛 ServiceException 指定重复类错误码）
     * @return 生成的未被占用编码
     */
    String createCodeUnique(String bizType, String prefixOverride, java.util.function.Consumer<String> occupancyCheck);

    /**
     * 预览下一个编码（不消费序号，供管理页实时预览）
     *
     * @param id 规则编号
     * @return 下一个编码
     */
    String previewCode(Long id);

    /**
     * 创建编码规则
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCodeRule(@Valid CodeRuleSaveReqVO createReqVO);

    /**
     * 更新编码规则（bizType 不可改；不修改 currentSn/lastResetKey）
     *
     * @param updateReqVO 更新信息
     */
    void updateCodeRule(@Valid CodeRuleSaveReqVO updateReqVO);

    /**
     * 删除编码规则（内置规则禁止删除）
     *
     * @param id 编号
     */
    void deleteCodeRule(Long id);

    /**
     * 批量删除编码规则（内置规则禁止删除）
     *
     * @param ids 编号列表
     */
    void deleteCodeRuleList(List<Long> ids);

    /**
     * 获得编码规则
     *
     * @param id 编号
     * @return 编码规则
     */
    CodeRuleDO getCodeRule(Long id);

    /**
     * 获得编码规则分页
     *
     * @param pageReqVO 分页查询
     * @return 编码规则分页
     */
    PageResult<CodeRuleDO> getCodeRulePage(CodeRulePageReqVO pageReqVO);

}
