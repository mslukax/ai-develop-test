package com.rental.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rental.module.system.entity.Menu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface MenuMapper extends BaseMapper<Menu> {
    List<Menu> selectAllMenus();
    List<Menu> selectMenusByRoleId(@Param("roleId") Long roleId);
}
