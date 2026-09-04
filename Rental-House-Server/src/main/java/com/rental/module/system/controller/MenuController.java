package com.rental.module.system.controller;

import com.rental.common.api.Result;
import com.rental.module.system.entity.Menu;
import com.rental.module.system.service.MenuService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/menu")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/tree")
    public Result<List<Menu>> tree() { return Result.success(menuService.tree()); }

    @GetMapping("/current")
    public Result<List<Menu>> current() { return Result.success(menuService.getCurrentUserMenus()); }

    @PostMapping
    public Result<Void> save(@RequestBody Menu menu) { menuService.save(menu); return Result.success(); }

    @PutMapping
    public Result<Void> update(@RequestBody Menu menu) { menuService.update(menu); return Result.success(); }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { menuService.delete(id); return Result.success(); }
}
