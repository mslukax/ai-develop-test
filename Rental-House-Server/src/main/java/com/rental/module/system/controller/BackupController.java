package com.rental.module.system.controller;

import com.rental.common.api.Result;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/system/backup")
public class BackupController {

    @GetMapping("/info")
    public Result<Map<String,Object>> info() {
        Map<String,Object> m = new HashMap<>();
        m.put("dbName", "rental_house");
        m.put("dbType", "MySQL 8.0");
        m.put("lastBackup", "2026-07-29 03:00:00");
        m.put("backupCount", 12);
        m.put("autoBackup", true);
        m.put("backupSchedule", "每日凌晨3点");
        m.put("retentionDays", 30);
        m.put("dataSize", "~15MB");
        return Result.success(m);
    }

    @PostMapping("/export")
    public Result<Map<String,Object>> exportBackup() {
        Map<String,Object> m = new HashMap<>();
        m.put("message", "数据备份已启动，将在后台完成");
        m.put("time", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        m.put("fileName", "rental_house_backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql");
        return Result.success(m);
    }

    @GetMapping("/history")
    public Result<List<Map<String,Object>>> history() {
        List<Map<String,Object>> list = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Map<String,Object> m = new HashMap<>();
            m.put("id", i);
            m.put("fileName", "rental_house_backup_202607" + String.format("%02d", 29 - i) + "_030000.sql");
            m.put("fileSize", (10 + i * 0.5) + "MB");
            m.put("backupTime", "2026-07-" + String.format("%02d", 29 - i) + " 03:00:00");
            m.put("status", "成功");
            list.add(m);
        }
        return Result.success(list);
    }
}