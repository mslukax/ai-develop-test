package com.rental.module.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.api.Result;
import com.rental.module.system.entity.LoginLog;
import com.rental.module.system.entity.OperationLog;
import com.rental.module.system.service.LogService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/system/log")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping("/login")
    public Result<Page<LoginLog>> loginLog(@RequestParam(defaultValue = "1") long pageNum,
                                            @RequestParam(defaultValue = "10") long pageSize,
                                            @RequestParam(required = false) String username) {
        return Result.success(logService.loginLogPage(pageNum, pageSize, username));
    }

    @GetMapping("/oper")
    public Result<Page<OperationLog>> operLog(@RequestParam(defaultValue = "1") long pageNum,
                                               @RequestParam(defaultValue = "10") long pageSize,
                                               @RequestParam(required = false) String title) {
        return Result.success(logService.operLogPage(pageNum, pageSize, title));
    }
}
