package com.rental.module.notify.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.api.Result;
import com.rental.module.notify.entity.Notification;
import com.rental.module.notify.service.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notify")
public class NotificationController {
    private final NotificationService notificationService;
    public NotificationController(NotificationService s) { this.notificationService = s; }

    @GetMapping("/page")
    public Result<Page<Notification>> page(@RequestParam(defaultValue="1") long pn, @RequestParam(defaultValue="10") long ps,
                                            @RequestParam(required=false) Integer isRead) {
        return Result.success(notificationService.page(pn, ps, isRead));
    }
    @GetMapping("/unread-count") public Result<Long> unreadCount() { return Result.success(notificationService.unreadCount()); }
    @PutMapping("/read/{id}") public Result<Void> markRead(@PathVariable Long id) { notificationService.markRead(id); return Result.success(); }
    @PutMapping("/read-all") public Result<Void> markAllRead() { notificationService.markAllRead(); return Result.success(); }
}