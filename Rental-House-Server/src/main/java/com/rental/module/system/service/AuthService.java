package com.rental.module.system.service;

import cn.hutool.crypto.digest.BCrypt;
import com.rental.common.api.ResultCode;
import com.rental.common.exception.BusinessException;
import com.rental.common.security.JwtUtils;
import com.rental.common.security.LoginUser;
import com.rental.common.security.SecurityContext;
import com.rental.module.system.dto.LoginDTO;
import com.rental.module.system.dto.LoginVO;
import com.rental.module.system.entity.LoginLog;
import com.rental.module.system.entity.Role;
import com.rental.module.system.entity.User;
import com.rental.module.system.mapper.LoginLogMapper;
import com.rental.module.system.mapper.RoleMapper;
import com.rental.module.system.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final LoginLogMapper loginLogMapper;
    private final JwtUtils jwtUtils;

    public AuthService(UserMapper userMapper, RoleMapper roleMapper,
                       LoginLogMapper loginLogMapper, JwtUtils jwtUtils) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.loginLogMapper = loginLogMapper;
        this.jwtUtils = jwtUtils;
    }

    public LoginVO login(LoginDTO dto, HttpServletRequest request) {
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            saveLoginLog(dto.getUsername(), 0, "用户名或密码错误", request);
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        if (user.getStatus() != 1) {
            saveLoginLog(dto.getUsername(), 0, "账号已被禁用", request);
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }
        List<String> perms = userMapper.selectPermsByUserId(user.getId());
        String token = jwtUtils.generate(user.getId(), user.getUsername(), perms);
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(request.getRemoteAddr());
        userMapper.updateById(user);
        saveLoginLog(user.getUsername(), 1, "登录成功", request);
        return buildLoginVO(user, token);
    }

    public LoginVO getUserInfo() {
        LoginUser loginUser = SecurityContext.get();
        User user = userMapper.selectById(loginUser.getUserId());
        if (user == null) throw new BusinessException(ResultCode.NOT_FOUND);
        return buildLoginVO(user, null);
    }

    public void changePassword(String oldPassword, String newPassword) {
        LoginUser loginUser = SecurityContext.get();
        User user = userMapper.selectById(loginUser.getUserId());
        if (!BCrypt.checkpw(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        user.setPassword(BCrypt.hashpw(newPassword));
        userMapper.updateById(user);
    }

    private LoginVO buildLoginVO(User user, String token) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setPermissions(userMapper.selectPermsByUserId(user.getId()));
        if (user.getRoleId() != null) {
            Role role = roleMapper.selectById(user.getRoleId());
            if (role != null) vo.setRoleName(role.getRoleName());
        }
        return vo;
    }

    private void saveLoginLog(String username, int status, String msg, HttpServletRequest request) {
        LoginLog log = new LoginLog();
        log.setUsername(username);
        log.setStatus(status);
        log.setMsg(msg);
        log.setLoginTime(LocalDateTime.now());
        log.setLoginIp(request.getRemoteAddr());
        log.setBrowser(request.getHeader("User-Agent"));
        loginLogMapper.insert(log);
    }
}
