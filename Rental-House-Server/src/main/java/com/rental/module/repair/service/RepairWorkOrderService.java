package com.rental.module.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.common.security.SecurityContext;
import com.rental.module.repair.entity.RepairWorkOrder;
import com.rental.module.repair.mapper.RepairWorkOrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class RepairWorkOrderService {
    private final RepairWorkOrderMapper repairMapper;

    public RepairWorkOrderService(RepairWorkOrderMapper repairMapper) {
        this.repairMapper = repairMapper;
    }

    public IPage<RepairWorkOrder> page(long pageNum, long pageSize, Integer status, String repairType, String roomNo, String tenantName) {
        return repairMapper.selectRepairPage(new Page<>(pageNum, pageSize), status, repairType, roomNo, tenantName);
    }

    public RepairWorkOrder getById(Long id) {
        return repairMapper.selectById(id);
    }

    @Transactional
    public void save(RepairWorkOrder order) {
        order.setWorkOrderNo(generateNo());
        order.setStatus(order.getStatus() == null ? 0 : order.getStatus());
        order.setPriority(order.getPriority() == null ? 2 : order.getPriority());
        order.setCost(order.getCost() == null ? BigDecimal.ZERO : order.getCost());
        try {
            order.setReportUser(SecurityContext.currentUsername());
        } catch (Exception e) {
            order.setReportUser("系统");
        }
        repairMapper.insert(order);
    }

    public void update(RepairWorkOrder order) {
        repairMapper.updateById(order);
    }

    public void delete(Long id) {
        repairMapper.deleteById(id);
    }

    public void updateStatus(Long id, Integer status) {
        RepairWorkOrder order = repairMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("工单不存在");
        }
        if (status == null || status < 0 || status > 3) {
            throw new BusinessException("工单状态不合法");
        }
        order.setStatus(status);
        if (status == 2) {
            order.setFinishTime(LocalDateTime.now());
        }
        repairMapper.updateById(order);
    }

    private String generateNo() {
        return "GX" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(1, 10000));
    }
}
