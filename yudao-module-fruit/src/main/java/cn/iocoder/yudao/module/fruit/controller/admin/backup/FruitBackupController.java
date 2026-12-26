package cn.iocoder.yudao.module.fruit.controller.admin.backup;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupPageReqVO;
import cn.iocoder.yudao.module.fruit.controller.admin.backup.vo.FruitBackupRespVO;
import cn.iocoder.yudao.module.fruit.service.backup.FruitBackupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 数据备份管理（BE-8.7）
 */
@Tag(name = "管理后台 - 数据备份")
@RestController
@RequestMapping("/fruit/backup")
@Validated
public class FruitBackupController {

    @Resource
    private FruitBackupService backupService;

    @GetMapping("/page")
    @Operation(summary = "获得备份记录分页")
    @PreAuthorize("@ss.hasPermission('fruit:backup:query')")
    public CommonResult<PageResult<FruitBackupRespVO>> pageBackup(@Valid FruitBackupPageReqVO pageReqVO) {
        return success(backupService.pageBackup(pageReqVO));
    }

    @PostMapping("/manual")
    @Operation(summary = "手动触发备份")
    @PreAuthorize("@ss.hasPermission('fruit:backup:manual')")
    public CommonResult<FruitBackupRespVO> manualBackup() {
        return success(backupService.triggerBackup("MANUAL", SecurityFrameworkUtils.getLoginUserNickname()));
    }

}
