package com.rental.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.api.Result;
import com.rental.module.system.entity.Role;
import com.rental.module.system.service.RoleService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/role")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping("/list")
    public Result<List<Role>> list() { return Result.success(roleService.list()); }

    @GetMapping("/page")
    public Result<Page<Role>> page(@RequestParam(defaultValue = "1") long pageNum,
                                    @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(roleService.page(pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Role> get(@PathVariable Long id) { return Result.success(roleService.getById(id)); }

    @PostMapping
    public Result<Void> save(@RequestBody Role role) { roleService.save(role); return Result.success(); }

    @PutMapping
    public Result<Void> update(@RequestBody Role role) { roleService.update(role); return Result.success(); }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { roleService.delete(id); return Result.success(); }

    @GetMapping("/menus/{roleId}")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) { return Result.success(roleService.getMenuIds(roleId)); }

    @PutMapping("/menus/{roleId}")
    public Result<Void> assignMenus(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(roleId, menuIds);
        return Result.success();
    }
}
