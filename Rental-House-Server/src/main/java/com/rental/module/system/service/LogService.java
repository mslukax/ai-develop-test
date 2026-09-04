package com.rental.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.module.system.entity.LoginLog;
import com.rental.module.system.entity.OperationLog;
import com.rental.module.system.mapper.LoginLogMapper;
import com.rental.module.system.mapper.OperationLogMapper;
import org.springframework.stereotype.Service;

@Service
public class LogService {

    private final LoginLogMapper loginLogMapper;
    private final OperationLogMapper operationLogMapper;

    public LogService(LoginLogMapper loginLogMapper, OperationLogMapper operationLogMapper) {
        this.loginLogMapper = loginLogMapper;
        this.operationLogMapper = operationLogMapper;
    }

    public Page<LoginLog> loginLogPage(long pageNum, long pageSize, String username) {
        LambdaQueryWrapper<LoginLog> w = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) w.like(LoginLog::getUsername, username);
        return loginLogMapper.selectPage(new Page<>(pageNum, pageSize), w.orderByDesc(LoginLog::getLoginTime));
    }

    public Page<OperationLog> operLogPage(long pageNum, long pageSize, String title) {
        LambdaQueryWrapper<OperationLog> w = new LambdaQueryWrapper<>();
        if (title != null && !title.isEmpty()) w.like(OperationLog::getTitle, title);
        return operationLogMapper.selectPage(new Page<>(pageNum, pageSize), w.orderByDesc(OperationLog::getOperTime));
    }
}
