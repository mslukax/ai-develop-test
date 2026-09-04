package com.rental.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.system.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserMapper extends BaseMapper<User> {
    User selectByUsername(@Param("username") String username);
    IPage<User> selectUserPage(IPage<User> page, @Param("username") String username,
                               @Param("phone") String phone, @Param("status") Integer status);
    List<String> selectPermsByUserId(@Param("userId") Long userId);
}
