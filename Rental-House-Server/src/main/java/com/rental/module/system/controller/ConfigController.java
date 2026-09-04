package com.rental.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.api.Result;
import com.rental.module.system.entity.SysConfig;
import com.rental.module.system.service.ConfigService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/system/config")
public class ConfigController {

    private final ConfigService configService;

    public ConfigController(ConfigService configService) {
        this.configService = configService;
    }

    @GetMapping("/page")
    public Result<Page<SysConfig>> page(@RequestParam(defaultValue = "1") long pageNum,
                                         @RequestParam(defaultValue = "10") long pageSize,
                                         @RequestParam(required = false) String configName) {
        return Result.success(configService.page(pageNum, pageSize, configName));
    }

    @GetMapping("/{id}")
    public Result<SysConfig> get(@PathVariable Long id) { return Result.success(configService.getById(id)); }

    @GetMapping("/key/{key}")
    public Result<String> getByKey(@PathVariable String key) { return Result.success(configService.getValueByKey(key)); }

    @PostMapping
    public Result<Void> save(@RequestBody SysConfig config) { configService.save(config); return Result.success(); }

    @PutMapping
    public Result<Void> update(@RequestBody SysConfig config) { configService.update(config); return Result.success(); }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { configService.delete(id); return Result.success(); }
}
