package com.rental.module.house.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.house.entity.Room;
import org.apache.ibatis.annotations.Param;

public interface RoomMapper extends BaseMapper<Room> {
    IPage<Room> selectRoomPage(IPage<Room> page, @Param("buildingId") Long buildingId, @Param("roomNo") String roomNo, @Param("status") Integer status);
    int countByStatus(@Param("status") Integer status);
}
