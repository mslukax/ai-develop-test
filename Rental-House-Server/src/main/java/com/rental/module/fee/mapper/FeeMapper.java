package com.rental.module.fee.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.fee.entity.Fee;
import org.apache.ibatis.annotations.Param;

public interface FeeMapper extends BaseMapper<Fee> {
    IPage<Fee> selectFeePage(IPage<Fee> page, @Param("feeType") String feeType, @Param("status") Integer status,
                             @Param("period") String period, @Param("buildingId") Long buildingId, @Param("roomId") Long roomId);
}
