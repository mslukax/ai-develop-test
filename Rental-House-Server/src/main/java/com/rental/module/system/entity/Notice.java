package com.rental.module.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;
@TableName("sys_notice")
public class Notice extends BaseEntity {
    private Long id;
    private String title;
    private String content;
    private Integer noticeType;
    private Integer status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getNoticeType() { return noticeType; }
    public void setNoticeType(Integer noticeType) { this.noticeType = noticeType; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
