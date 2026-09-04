package com.rental.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.module.system.entity.Notice;
import com.rental.module.system.mapper.NoticeMapper;
import org.springframework.stereotype.Service;

@Service
public class NoticeService {

    private final NoticeMapper noticeMapper;

    public NoticeService(NoticeMapper noticeMapper) {
        this.noticeMapper = noticeMapper;
    }

    public Page<Notice> page(long pageNum, long pageSize, String title) {
        LambdaQueryWrapper<Notice> w = new LambdaQueryWrapper<>();
        if (title != null && !title.isEmpty()) w.like(Notice::getTitle, title);
        return noticeMapper.selectPage(new Page<>(pageNum, pageSize), w.orderByDesc(Notice::getCreateTime));
    }

    public Notice getById(Long id) { return noticeMapper.selectById(id); }
    public void save(Notice n) { noticeMapper.insert(n); }
    public void update(Notice n) { noticeMapper.updateById(n); }
    public void delete(Long id) { noticeMapper.deleteById(id); }
}
