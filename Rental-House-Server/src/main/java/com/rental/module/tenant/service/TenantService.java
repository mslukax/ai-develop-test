package com.rental.module.tenant.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.module.tenant.entity.Tenant;
import com.rental.module.tenant.mapper.TenantMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TenantService {
    private final TenantMapper tenantMapper;
    public TenantService(TenantMapper tenantMapper) { this.tenantMapper = tenantMapper; }

    public IPage<Tenant> page(long pn, long ps, String name, String phone, Integer status) {
        return tenantMapper.selectTenantPage(new Page<>(pn, ps), name, phone, status);
    }
    public List<Tenant> list() { return tenantMapper.selectList(null); }
    public Tenant getById(Long id) { return tenantMapper.selectById(id); }
    public void save(Tenant t) { tenantMapper.insert(t); }
    public void update(Tenant t) { tenantMapper.updateById(t); }
    public void delete(Long id) { tenantMapper.deleteById(id); }
    public void updateStatus(Long id, Integer st) {
        Tenant t = tenantMapper.selectById(id);
        if (t == null) throw new BusinessException("租客不存在");
        t.setStatus(st); tenantMapper.updateById(t);
    }
}