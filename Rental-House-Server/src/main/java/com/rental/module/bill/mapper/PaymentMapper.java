package com.rental.module.bill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.bill.entity.Payment;
import org.apache.ibatis.annotations.Param;

public interface PaymentMapper extends BaseMapper<Payment> {
    IPage<Payment> selectPaymentPage(IPage<Payment> page, @Param("billNo") String billNo,
                                     @Param("buildingId") Long buildingId, @Param("roomId") Long roomId,
                                     @Param("tenantName") String tenantName);
}
