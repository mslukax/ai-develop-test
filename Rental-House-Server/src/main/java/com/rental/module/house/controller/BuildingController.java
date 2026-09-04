package com.rental.module.house.controller;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.house.entity.Building;
import com.rental.module.house.service.BuildingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/house/building")
public class BuildingController {
    private final BuildingService buildingService;
    public BuildingController(BuildingService s) { this.buildingService = s; }
    @GetMapping("/page")
    public Result<PageResult<Building>> page(@RequestParam(defaultValue = "1") long pageNum, @RequestParam(defaultValue = "10") long pageSize, @RequestParam(required = false) String name) {
        IPage<Building> result = buildingService.page(pageNum, pageSize, name);
        return Result.success(PageResult.of(result));
    }
    @GetMapping("/list") public Result<List<Building>> list() { return Result.success(buildingService.list()); }
    @GetMapping("/{id}") public Result<Building> get(@PathVariable Long id) { return Result.success(buildingService.getById(id)); }
    @PostMapping public Result<Void> save(@RequestBody Building b) { buildingService.save(b); return Result.success(); }
    @PutMapping public Result<Void> update(@RequestBody Building b) { buildingService.update(b); return Result.success(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { buildingService.delete(id); return Result.success(); }
}
