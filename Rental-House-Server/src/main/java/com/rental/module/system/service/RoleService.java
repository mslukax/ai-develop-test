package com.rental.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.module.system.entity.Role;
import com.rental.module.system.mapper.RoleMapper;
import com.rental.module.system.mapper.RoleMenuMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RoleService {

    private final RoleMapper roleMapper;
    private final RoleMenuMapper roleMenuMapper;

    public RoleService(RoleMapper roleMapper, RoleMenuMapper roleMenuMapper) {
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
    }

    public List<Role> list() {
        return roleMapper.selectList(new LambdaQueryWrapper<Role>().orderByAsc(Role::getSort));
    }

    public Page<Role> page(long pageNum, long pageSize) {
        return roleMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Role>().orderByAsc(Role::getSort));
    }

    public Role getById(Long id) { return roleMapper.selectById(id); }
    public void save(Role role) { roleMapper.insert(role); }
    public void update(Role role) { roleMapper.updateById(role); }

    public void delete(Long id) {
        roleMapper.deleteById(id);
        roleMenuMapper.deleteByRoleId(id);
    }

    public List<Long> getMenuIds(Long roleId) { return roleMenuMapper.selectMenuIds(roleId); }

    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMenuMapper.batchInsert(roleId, menuIds);
        }
    }
}
