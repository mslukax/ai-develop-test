package com.rental.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.api.Result;
import com.rental.module.system.entity.DictData;
import com.rental.module.system.entity.DictType;
import com.rental.module.system.service.DictService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/system/dict")
public class DictController {

    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    @GetMapping("/type/page")
    public Result<Page<DictType>> typePage(@RequestParam(defaultValue = "1") long pageNum,
                                            @RequestParam(defaultValue = "10") long pageSize,
                                            @RequestParam(required = false) String dictName) {
        return Result.success(dictService.typePage(pageNum, pageSize, dictName));
    }

    @GetMapping("/data/{dictType}")
    public Result<List<DictData>> getDataByType(@PathVariable String dictType) {
        return Result.success(dictService.getDataByType(dictType));
    }

    @GetMapping("/data/page")
    public Result<Page<DictData>> dataPage(@RequestParam(defaultValue = "1") long pageNum,
                                            @RequestParam(defaultValue = "10") long pageSize,
                                            @RequestParam(required = false) String dictType) {
        return Result.success(dictService.dataPage(pageNum, pageSize, dictType));
    }

    @PostMapping("/type")
    public Result<Void> saveType(@RequestBody DictType dictType) { dictService.saveType(dictType); return Result.success(); }

    @PutMapping("/type")
    public Result<Void> updateType(@RequestBody DictType dictType) { dictService.updateType(dictType); return Result.success(); }

    @DeleteMapping("/type/{id}")
    public Result<Void> deleteType(@PathVariable Long id) { dictService.deleteType(id); return Result.success(); }

    @PostMapping("/data")
    public Result<Void> saveData(@RequestBody DictData dictData) { dictService.saveData(dictData); return Result.success(); }

    @PutMapping("/data")
    public Result<Void> updateData(@RequestBody DictData dictData) { dictService.updateData(dictData); return Result.success(); }

    @DeleteMapping("/data/{id}")
    public Result<Void> deleteData(@PathVariable Long id) { dictService.deleteData(id); return Result.success(); }
}
