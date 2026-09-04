package com.rental.module.notify.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.security.SecurityContext;
import com.rental.module.contract.entity.Contract;
import com.rental.module.contract.mapper.ContractMapper;
import com.rental.module.notify.entity.Notification;
import com.rental.module.notify.mapper.NotificationMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationMapper notificationMapper;
    private final ContractMapper contractMapper;
    public NotificationService(NotificationMapper m, ContractMapper c) { this.notificationMapper = m; this.contractMapper = c; }

    // 当前用户通知
    public Page<Notification> page(long pn, long ps, Integer isRead) {
        Long userId = SecurityContext.currentUserId();
        var w = new LambdaQueryWrapper<Notification>().eq(Notification::getUserId, userId).eq(Notification::getDeleted, 0);
        if (isRead != null) w.eq(Notification::getIsRead, isRead);
        return notificationMapper.selectPage(new Page<>(pn, ps), w.orderByDesc(Notification::getCreateTime));
    }

    public long unreadCount() {
        try {
            Long userId = SecurityContext.currentUserId();
            return notificationMapper.selectCount(new LambdaQueryWrapper<Notification>().eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0).eq(Notification::getDeleted, 0));
        } catch (Exception e) { return 0; }
    }

    public void markRead(Long id) {
        Notification n = notificationMapper.selectById(id);
        if (n != null) { n.setIsRead(1); notificationMapper.updateById(n); }
    }

    public void markAllRead() {
        Long userId = SecurityContext.currentUserId();
        var list = notificationMapper.selectList(new LambdaQueryWrapper<Notification>().eq(Notification::getUserId, userId).eq(Notification::getIsRead, 0));
        list.forEach(n -> { n.setIsRead(1); notificationMapper.updateById(n); });
    }

    // 创建通知
    public void create(Notification n) {
        n.setCreateTime(LocalDateTime.now());
        n.setIsRead(0);
        n.setDeleted(0);
        notificationMapper.insert(n);
    }

    // ===== 定时提醒任务 =====
    @Scheduled(cron = "0 0 8 * * ?") // 每天早上8点
    public void checkContractExpiry() {
        List<Contract> expiring30 = contractMapper.selectExpiringSoon(30);
        List<Contract> expiring7 = contractMapper.selectExpiringSoon(7);
        for (Contract c : expiring30) {
            if (notificationMapper.selectCount(new LambdaQueryWrapper<Notification>()
                    .eq(Notification::getBizId, c.getId()).eq(Notification::getBizType, "contract_expire")) == 0) {
                Notification n = new Notification(); n.setUserId(1L); n.setTitle("合同即将到期");
                n.setContent("租客 " + c.getTenantName() + " 的合同 " + c.getContractNo() + " 将于 " + c.getEndDate() + " 到期");
                n.setNotifyType(1); n.setBizType("contract_expire"); n.setBizId(c.getId()); create(n);
            }
        }
    }

    @Scheduled(cron = "0 0 9 * * ?") // 每天早上9点
    public void checkOverdueBills() {
        // 逾期提醒通过账单模块接口触发，这里简化处理
    }

    @Scheduled(cron = "0 0 10 28 * ?") // 每月28号
    public void remindMeterReading() {
        Notification n = new Notification(); n.setUserId(1L);
        n.setTitle("抄表提醒"); n.setContent("请及时完成本月水电燃气抄表工作");
        n.setNotifyType(3); n.setBizType("meter_reading"); create(n);
    }
}