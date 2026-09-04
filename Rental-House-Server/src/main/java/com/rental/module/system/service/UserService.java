package com.rental.module.system.service;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.common.security.SecurityContext;
import com.rental.module.system.dto.UserDTO;
import com.rental.module.system.entity.User;
import com.rental.module.system.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public IPage<User> page(long pageNum, long pageSize, String username, String phone, Integer status) {
        return userMapper.selectUserPage(new Page<>(pageNum, pageSize), username, phone, status);
    }

    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    public void save(UserDTO dto) {
        checkUsernameUnique(dto.getUsername(), null);
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(StringUtils.hasText(dto.getPassword()) ? dto.getPassword() : "123456"));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        user.setRoleId(dto.getRoleId());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        user.setRemark(dto.getRemark());
        userMapper.insert(user);
    }

    public void update(UserDTO dto) {
        User user = userMapper.selectById(dto.getId());
        if (user == null) throw new BusinessException("用户不存在");
        checkUsernameUnique(dto.getUsername(), dto.getId());
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setGender(dto.getGender());
        user.setRoleId(dto.getRoleId());
        user.setStatus(dto.getStatus());
        user.setRemark(dto.getRemark());
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(BCrypt.hashpw(dto.getPassword()));
        }
        userMapper.updateById(user);
    }

    public void delete(Long id) {
        if (id.equals(SecurityContext.currentUserId())) throw new BusinessException("不能删除当前登录用户");
        userMapper.deleteById(id);
    }

    public void resetPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) throw new BusinessException("用户不存在");
        user.setPassword(BCrypt.hashpw("123456"));
        userMapper.updateById(user);
    }

    private void checkUsernameUnique(String username, Long excludeId) {
        if (!StringUtils.hasText(username)) {
            throw new BusinessException("用户名不能为空");
        }
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username.trim());
        if (excludeId != null) {
            w.ne(User::getId, excludeId);
        }
        if (userMapper.selectCount(w) > 0) {
            throw new BusinessException("用户名重复");
        }
    }
}
