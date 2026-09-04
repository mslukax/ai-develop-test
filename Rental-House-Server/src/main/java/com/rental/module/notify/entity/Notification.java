package com.rental.module.notify.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("biz_notification")
public class Notification {
    private Long id; private Long userId; private String title; private String content;
    private Integer notifyType; private String bizType; private Long bizId;
    private Integer isRead; private LocalDateTime createTime; private Integer deleted;

    public Long getId() { return id; } public void setId(Long v) { this.id = v; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { this.userId = v; }
    public String getTitle() { return title; } public void setTitle(String v) { this.title = v; }
    public String getContent() { return content; } public void setContent(String v) { this.content = v; }
    public Integer getNotifyType() { return notifyType; } public void setNotifyType(Integer v) { this.notifyType = v; }
    public String getBizType() { return bizType; } public void setBizType(String v) { this.bizType = v; }
    public Long getBizId() { return bizId; } public void setBizId(Long v) { this.bizId = v; }
    public Integer getIsRead() { return isRead; } public void setIsRead(Integer v) { this.isRead = v; }
    public LocalDateTime getCreateTime() { return createTime; } public void setCreateTime(LocalDateTime v) { this.createTime = v; }
    public Integer getDeleted() { return deleted; } public void setDeleted(Integer v) { this.deleted = v; }
}