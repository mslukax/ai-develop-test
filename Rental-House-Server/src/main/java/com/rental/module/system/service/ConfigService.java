package com.rental.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.module.system.entity.SysConfig;
import com.rental.module.system.mapper.SysConfigMapper;
import org.springframework.stereotype.Service;

@Service
public class ConfigService {

    private final SysConfigMapper configMapper;

    public ConfigService(SysConfigMapper configMapper) {
        this.configMapper = configMapper;
    }

    public Page<SysConfig> page(long pageNum, long pageSize, String configName) {
        LambdaQueryWrapper<SysConfig> w = new LambdaQueryWrapper<>();
        if (configName != null && !configName.isEmpty()) w.like(SysConfig::getConfigName, configName);
        return configMapper.selectPage(new Page<>(pageNum, pageSize), w);
    }

    public SysConfig getById(Long id) { return configMapper.selectById(id); }
    public String getValueByKey(String key) {
        SysConfig c = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, key));
        return c != null ? c.getConfigValue() : null;
    }
    public void save(SysConfig c) { configMapper.insert(c); }
    public void update(SysConfig c) { configMapper.updateById(c); }
    public void delete(Long id) { configMapper.deleteById(id); }
}
