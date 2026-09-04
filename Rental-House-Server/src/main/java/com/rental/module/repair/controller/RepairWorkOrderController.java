package com.rental.module.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.repair.entity.RepairWorkOrder;
import com.rental.module.repair.service.RepairWorkOrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/repair")
public class RepairWorkOrderController {
    private final RepairWorkOrderService repairService;

    public RepairWorkOrderController(RepairWorkOrderService repairService) {
        this.repairService = repairService;
    }

    @GetMapping("/page")
    public Result<PageResult<RepairWorkOrder>> page(@RequestParam(defaultValue = "1") long pageNum,
                                                    @RequestParam(defaultValue = "10") long pageSize,
                                                    @RequestParam(required = false) Integer status,
                                                    @RequestParam(required = false) String repairType,
                                                    @RequestParam(required = false) String roomNo,
                                                    @RequestParam(required = false) String tenantName) {
        IPage<RepairWorkOrder> page = repairService.page(pageNum, pageSize, status, repairType, roomNo, tenantName);
        return Result.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    public Result<RepairWorkOrder> get(@PathVariable Long id) {
        return Result.success(repairService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody RepairWorkOrder order) {
        repairService.save(order);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody RepairWorkOrder order) {
        repairService.update(order);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        repairService.delete(id);
        return Result.success();
    }

    @PutMapping("/status/{id}/{status}")
    public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) {
        repairService.updateStatus(id, status);
        return Result.success();
    }
}
