package com.rental.module.bill.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.bill.entity.Bill;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface BillMapper extends BaseMapper<Bill> {
    IPage<Bill> selectBillPage(IPage<Bill> page, @Param("status") Integer status, @Param("billType") Integer billType,
                                @Param("tenantName") String tenantName, @Param("billPeriod") String billPeriod,
                                @Param("buildingId") Long buildingId, @Param("roomId") Long roomId);
    List<Bill> selectOverdueBills();
    BigDecimal sumPaidAmount();
    List<Map<String,Object>> monthlyIncome(@Param("months") int months);
}
