package com.rental.module.fee.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.module.fee.entity.Fee;
import com.rental.module.fee.entity.MeterReading;
import com.rental.module.fee.mapper.FeeMapper;
import com.rental.module.fee.mapper.MeterReadingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class FeeService {
    private final FeeMapper feeMapper;
    private final MeterReadingMapper meterReadingMapper;
    public FeeService(FeeMapper f, MeterReadingMapper m) { this.feeMapper = f; this.meterReadingMapper = m; }

    // Fee CRUD
    public IPage<Fee> feePage(long pn, long ps, String feeType, Integer status, String period, Long buildingId, Long roomId) {
        return feeMapper.selectFeePage(new Page<>(pn, ps), feeType, status, period, buildingId, roomId);
    }
    public void saveFee(Fee f) { f.setStatus(0); feeMapper.insert(f); }
    public void saveFees(List<Fee> fees) {
        for (Fee f : fees) {
            if (f == null || f.getAmount() == null) continue;
            f.setStatus(0);
            feeMapper.insert(f);
        }
    }
    public void updateFee(Fee f) { feeMapper.updateById(f); }
    @Transactional
    public void updateFees(List<Fee> fees) {
        for (Fee f : fees) {
            if (f == null || f.getAmount() == null) continue;
            if (f.getId() != null) {
                feeMapper.deleteById(f.getId());
                f.setId(null);
            }
            f.setStatus(0);
            feeMapper.insert(f);
        }
    }
    public void deleteFee(Long id) { feeMapper.deleteById(id); }

    // Meter reading CRUD
    public IPage<MeterReading> meterPage(long pn, long ps, Integer meterType, String period, Long buildingId, Long roomId) {
        return meterReadingMapper.selectMeterPage(new Page<>(pn, ps), meterType, period, buildingId, roomId);
    }
    public void saveMeterReading(MeterReading r) {
        saveMeterReadings(List.of(r));
    }
    public void saveMeterReadings(List<MeterReading> readings) {
        for (MeterReading r : readings) {
            if (r == null || r.getCurrentReading() == null) continue;
            computeMeterAmount(r);
            meterReadingMapper.insert(r);
        }
    }
    @Transactional
    public void updateMeterReadings(List<MeterReading> readings) {
        for (MeterReading r : readings) {
            if (r == null || r.getCurrentReading() == null) continue;
            if (r.getId() != null) {
                meterReadingMapper.deleteById(r.getId());
                r.setId(null);
            }
            computeMeterAmount(r);
            meterReadingMapper.insert(r);
        }
    }
    private void computeMeterAmount(MeterReading r) {
        BigDecimal last = r.getLastReading() != null ? r.getLastReading() : BigDecimal.ZERO;
        BigDecimal threshold = r.getMeterThreshold();
        BigDecimal usage;
        if (threshold != null && threshold.compareTo(BigDecimal.ZERO) > 0
                && r.getCurrentReading().compareTo(last) < 0) {
            usage = threshold.subtract(last).add(r.getCurrentReading());
        } else {
            usage = r.getCurrentReading().subtract(last);
        }
        r.setUsageAmount(usage);
        r.setAmount(r.getUnitPrice() != null ? usage.multiply(r.getUnitPrice()) : BigDecimal.ZERO);
    }
    public void deleteMeterReading(Long id) { meterReadingMapper.deleteById(id); }
}
