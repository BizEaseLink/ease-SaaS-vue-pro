package cn.iocoder.yudao.module.fruit.controller.admin.record;

import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.module.fruit.controller.admin.record.vo.*;
import cn.iocoder.yudao.module.fruit.dal.dataobject.batch.ProductionBatchDO;
import cn.iocoder.yudao.module.fruit.dal.dataobject.record.ProductionRecordDO;
import cn.iocoder.yudao.module.fruit.service.batch.ProductionBatchService;
import cn.iocoder.yudao.module.fruit.service.record.ProductionRecordService;
import cn.iocoder.yudao.module.fruit.util.BasicDataNameAssembler;

@Tag(name = "管理后台 - 生产记录")
@RestController
@RequestMapping("/fruit/production-record")
@Validated
public class ProductionRecordController {

    @Autowired
    private ProductionRecordService recordService;
    @Resource
    private ProductionBatchService batchService;
    @Resource
    private BasicDataNameAssembler nameAssembler;

    @PostMapping("/create")
    @Operation(summary = "创建生产记录")
    @PreAuthorize("@ss.hasPermission('fruit:production-record:create')")
    public CommonResult<Long> createRecord(@Valid @RequestBody ProductionRecordSaveReqVO createReqVO) {
        return success(recordService.createRecord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新生产记录")
    @PreAuthorize("@ss.hasPermission('fruit:production-record:update')")
    public CommonResult<Boolean> updateRecord(@Valid @RequestBody ProductionRecordSaveReqVO updateReqVO) {
        recordService.updateRecord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除生产记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:production-record:delete')")
    public CommonResult<Boolean> deleteRecord(@RequestParam("id") Long id) {
        recordService.deleteRecord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得生产记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:production-record:query')")
    public CommonResult<ProductionRecordRespVO> getRecord(@RequestParam("id") Long id) {
        ProductionRecordDO record = recordService.getRecord(id);
        ProductionRecordRespVO resp = BeanUtils.toBean(record, ProductionRecordRespVO.class);
        if (record != null) {
            // 打印展示名称装配（批次号 + 品种 + 员工）
            if (record.getProductionBatchId() != null) {
                ProductionBatchDO batch = batchService.getBatch(record.getProductionBatchId());
                if (batch != null) {
                    resp.setBatchNo(batch.getBatchNo());
                }
            }
            Set<Long> fruitTypeIds = new java.util.HashSet<>();
            fruitTypeIds.add(record.getFruitTypeId());
            Set<Long> employeeIds = new java.util.HashSet<>();
            employeeIds.add(record.getEmployeeId());
            Map<Long, String> fruitTypeNames = nameAssembler.getFruitTypeNameMap(fruitTypeIds);
            Map<Long, String> employeeNames = nameAssembler.getEmployeeNameMap(employeeIds);
            resp.setFruitTypeName(fruitTypeNames.get(record.getFruitTypeId()));
            resp.setEmployeeName(employeeNames.get(record.getEmployeeId()));
        }
        return success(resp);
    }

    @GetMapping("/page")
    @Operation(summary = "获得生产记录分页")
    @PreAuthorize("@ss.hasPermission('fruit:production-record:query')")
    public CommonResult<PageResult<ProductionRecordRespVO>> getRecordPage(@Valid ProductionRecordPageReqVO pageReqVO) {
        PageResult<ProductionRecordDO> pageResult = recordService.getRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProductionRecordRespVO.class));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认生产记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:production-record:confirm')")
    public CommonResult<Boolean> confirmRecord(@RequestParam("id") Long id) {
        recordService.confirmRecord(id);
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "反确认生产记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fruit:production-record:cancel')")
    public CommonResult<Boolean> cancelRecord(@RequestParam("id") Long id) {
        recordService.cancelRecord(id);
        return success(true);
    }

}
