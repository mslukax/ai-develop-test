package com.rental.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.api.Result;
import com.rental.module.system.entity.Notice;
import com.rental.module.system.service.NoticeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/system/notice")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping("/page")
    public Result<Page<Notice>> page(@RequestParam(defaultValue = "1") long pageNum,
                                      @RequestParam(defaultValue = "10") long pageSize,
                                      @RequestParam(required = false) String title) {
        return Result.success(noticeService.page(pageNum, pageSize, title));
    }

    @GetMapping("/{id}")
    public Result<Notice> get(@PathVariable Long id) { return Result.success(noticeService.getById(id)); }

    @PostMapping
    public Result<Void> save(@RequestBody Notice notice) { noticeService.save(notice); return Result.success(); }

    @PutMapping
    public Result<Void> update(@RequestBody Notice notice) { noticeService.update(notice); return Result.success(); }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) { noticeService.delete(id); return Result.success(); }
}
