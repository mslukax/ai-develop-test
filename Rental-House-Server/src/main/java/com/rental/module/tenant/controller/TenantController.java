package com.rental.module.tenant.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.tenant.entity.Tenant;
import com.rental.module.tenant.service.TenantService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/tenant")
public class TenantController {
    private final TenantService tenantService;
    public TenantController(TenantService s) { this.tenantService = s; }

    @GetMapping("/page")
    public Result<PageResult<Tenant>> page(@RequestParam(defaultValue="1") long pageNum, @RequestParam(defaultValue="10") long pageSize,
                                            @RequestParam(required=false) String name, @RequestParam(required=false) String phone,
                                            @RequestParam(required=false) Integer status) {
        return Result.success(PageResult.of(tenantService.page(pageNum, pageSize, name, phone, status)));
    }
    @GetMapping("/list") public Result<List<Tenant>> list() { return Result.success(tenantService.list()); }
    @GetMapping("/{id}") public Result<Tenant> get(@PathVariable Long id) { return Result.success(tenantService.getById(id)); }
    @PostMapping public Result<Void> save(@RequestBody Tenant t) { tenantService.save(t); return Result.success(); }
    @PutMapping public Result<Void> update(@RequestBody Tenant t) { tenantService.update(t); return Result.success(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { tenantService.delete(id); return Result.success(); }
    @PutMapping("/status/{id}/{status}") public Result<Void> updateStatus(@PathVariable Long id, @PathVariable Integer status) { tenantService.updateStatus(id, status); return Result.success(); }
}
