package com.rental.module.tenant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.tenant.entity.Tenant;
import org.apache.ibatis.annotations.Param;

public interface TenantMapper extends BaseMapper<Tenant> {
    IPage<Tenant> selectTenantPage(IPage<Tenant> page, @Param("name") String name,
                                    @Param("phone") String phone, @Param("status") Integer status);
}