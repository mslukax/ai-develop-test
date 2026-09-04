package com.rental.module.system.service;

import com.rental.common.exception.BusinessException;
import com.rental.common.security.SecurityContext;
import com.rental.module.system.entity.Menu;
import com.rental.module.system.entity.User;
import com.rental.module.system.mapper.MenuMapper;
import com.rental.module.system.mapper.UserMapper;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuService {

    private final MenuMapper menuMapper;
    private final UserMapper userMapper;

    public MenuService(MenuMapper menuMapper, UserMapper userMapper) {
        this.menuMapper = menuMapper;
        this.userMapper = userMapper;
    }

    public List<Menu> tree() {
        return buildTree(menuMapper.selectAllMenus(), 0L);
    }

    public List<Menu> getCurrentUserMenus() {
        User user = userMapper.selectById(SecurityContext.currentUserId());
        if (user == null || user.getRoleId() == null) return new ArrayList<>();
        return buildTree(menuMapper.selectMenusByRoleId(user.getRoleId()), 0L);
    }

    private List<Menu> buildTree(List<Menu> all, Long parentId) {
        return all.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .peek(m -> m.setChildren(buildTree(all, m.getId())))
                .collect(Collectors.toList());
    }

    public void save(Menu menu) { menuMapper.insert(menu); }
    public void update(Menu menu) { menuMapper.updateById(menu); }

    public void delete(Long id) {
        if (menuMapper.selectAllMenus().stream().anyMatch(m -> id.equals(m.getParentId()))) {
            throw new BusinessException("存在子菜单，不能删除");
        }
        menuMapper.deleteById(id);
    }
}
