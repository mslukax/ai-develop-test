package com.rental.module.fee.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.fee.entity.MeterReading;
import org.apache.ibatis.annotations.Param;

public interface MeterReadingMapper extends BaseMapper<MeterReading> {
    IPage<MeterReading> selectMeterPage(IPage<MeterReading> page, @Param("meterType") Integer meterType,
                                        @Param("period") String period, @Param("buildingId") Long buildingId, @Param("roomId") Long roomId);
}
