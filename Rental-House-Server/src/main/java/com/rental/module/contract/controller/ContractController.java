package com.rental.module.contract.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.contract.entity.Contract;
import com.rental.module.contract.service.ContractService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/contract")
public class ContractController {
    private final ContractService contractService;
    public ContractController(ContractService s) { this.contractService = s; }

    @GetMapping("/page")
    public Result<PageResult<Contract>> page(@RequestParam(defaultValue="1") long pageNum, @RequestParam(defaultValue="10") long pageSize,
                                              @RequestParam(required=false) Integer status, @RequestParam(required=false) String tenantName,
                                              @RequestParam(required=false) Long buildingId, @RequestParam(required=false) Long roomId) {
        return Result.success(PageResult.of(contractService.page(pageNum, pageSize, status, tenantName, buildingId, roomId)));
    }
    @GetMapping("/{id}") public Result<Contract> get(@PathVariable Long id) { return Result.success(contractService.getById(id)); }
    @PostMapping public Result<Void> save(@RequestBody Contract c) { contractService.save(c); return Result.success(); }
    @PutMapping public Result<Void> update(@RequestBody Contract c) { contractService.update(c); return Result.success(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { contractService.delete(id); return Result.success(); }
    @PutMapping("/terminate/{id}") public Result<Void> terminate(@PathVariable Long id) { contractService.terminate(id); return Result.success(); }
    @GetMapping("/expiring") public Result<List<Contract>> expiring(@RequestParam(defaultValue="30") int days) { return Result.success(contractService.expiringSoon(days)); }
}
