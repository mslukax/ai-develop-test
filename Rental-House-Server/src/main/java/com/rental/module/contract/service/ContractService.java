package com.rental.module.contract.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.module.contract.entity.Contract;
import com.rental.module.contract.mapper.ContractMapper;
import com.rental.module.house.entity.Room;
import com.rental.module.house.mapper.RoomMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ContractService {
    private final ContractMapper contractMapper;
    private final RoomMapper roomMapper;
    public ContractService(ContractMapper m, RoomMapper r) { this.contractMapper = m; this.roomMapper = r; }

    public IPage<Contract> page(long pn, long ps, Integer status, String tenantName, Long buildingId, Long roomId) {
        return contractMapper.selectContractPage(new Page<>(pn, ps), status, tenantName, buildingId, roomId);
    }
    public Contract getById(Long id) { return contractMapper.selectById(id); }

    @Transactional
    public void save(Contract c) {
        c.setContractNo(genNo());
        c.setStatus(1);
        contractMapper.insert(c);
        if (c.getRoomId() != null) {
            Room r = roomMapper.selectById(c.getRoomId());
            if (r != null) { r.setStatus(1); roomMapper.updateById(r); }
        }
    }
    public void update(Contract c) { contractMapper.updateById(c); }

    @Transactional
    public void delete(Long id) {
        Contract c = contractMapper.selectById(id);
        if (c == null) throw new BusinessException("合同不存在");
        contractMapper.deleteById(id);
        if (c.getRoomId() != null) {
            Room r = roomMapper.selectById(c.getRoomId());
            if (r != null && r.getStatus() == 1) { r.setStatus(0); roomMapper.updateById(r); }
        }
    }
    public void terminate(Long id) {
        Contract c = contractMapper.selectById(id);
        if (c == null) throw new BusinessException("合同不存在");
        c.setStatus(3); contractMapper.updateById(c);
        if (c.getRoomId() != null) {
            Room r = roomMapper.selectById(c.getRoomId());
            if (r != null) { r.setStatus(2); roomMapper.updateById(r); }
        }
    }
    public List<Contract> expiringSoon(int days) { return contractMapper.selectExpiringSoon(days); }
    private String genNo() {
        return "HT" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1, 1000));
    }
}
