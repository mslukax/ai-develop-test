package com.rental.module.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.repair.entity.RepairWorkOrder;
import org.apache.ibatis.annotations.Param;

public interface RepairWorkOrderMapper extends BaseMapper<RepairWorkOrder> {
    IPage<RepairWorkOrder> selectRepairPage(IPage<RepairWorkOrder> page,
                                            @Param("status") Integer status,
                                            @Param("repairType") String repairType,
                                            @Param("roomNo") String roomNo,
                                            @Param("tenantName") String tenantName);
}
