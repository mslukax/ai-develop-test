package com.rental.module.contract.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.module.contract.entity.Contract;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface ContractMapper extends BaseMapper<Contract> {
    IPage<Contract> selectContractPage(IPage<Contract> page, @Param("status") Integer status, @Param("tenantName") String tenantName,
                                       @Param("buildingId") Long buildingId, @Param("roomId") Long roomId);
    List<Contract> selectExpiringSoon(@Param("days") int days);
}
