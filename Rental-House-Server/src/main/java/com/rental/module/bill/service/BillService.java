package com.rental.module.bill.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rental.common.exception.BusinessException;
import com.rental.common.security.SecurityContext;
import com.rental.module.bill.dto.PaymentDTO;
import com.rental.module.bill.dto.BillDetail;
import com.rental.module.bill.entity.Bill;
import com.rental.module.bill.entity.Payment;
import com.rental.module.bill.mapper.BillMapper;
import com.rental.module.bill.mapper.PaymentMapper;
import com.rental.module.contract.entity.Contract;
import com.rental.module.contract.mapper.ContractMapper;
import com.rental.module.fee.entity.Fee;
import com.rental.module.fee.entity.MeterReading;
import com.rental.module.fee.mapper.FeeMapper;
import com.rental.module.fee.mapper.MeterReadingMapper;
import com.rental.module.house.entity.Room;
import com.rental.module.house.mapper.RoomMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class BillService {
    private final BillMapper billMapper;
    private final PaymentMapper paymentMapper;
    private final ContractMapper contractMapper;
    private final RoomMapper roomMapper;
    private final FeeMapper feeMapper;
    private final MeterReadingMapper meterReadingMapper;
    public BillService(BillMapper bm, PaymentMapper pm, ContractMapper cm, RoomMapper rm,
                       FeeMapper fm, MeterReadingMapper mm) {
        this.billMapper = bm;
        this.paymentMapper = pm;
        this.contractMapper = cm;
        this.roomMapper = rm;
        this.feeMapper = fm;
        this.meterReadingMapper = mm;
    }

    public IPage<Bill> page(long pn, long ps, Integer status, Integer billType, String tenantName, String billPeriod,
                            Long buildingId, Long roomId) {
        IPage<Bill> result = billMapper.selectBillPage(new Page<>(pn, ps), status, billType, tenantName, billPeriod, buildingId, roomId);
        fillBillDetails(result.getRecords());
        return result;
    }
    public Bill getById(Long id) {
        Bill bill = billMapper.selectById(id);
        if (bill != null) fillBillDetails(List.of(bill));
        return bill;
    }
    public void save(Bill b) { b.setBillNo(genNo()); b.setStatus(0); b.setPaidAmount(BigDecimal.ZERO); billMapper.insert(b); }
    public void update(Bill b) { billMapper.updateById(b); }
    @Transactional
    public void delete(Long id) {
        billMapper.deleteById(id);
        paymentMapper.delete(new LambdaQueryWrapper<Payment>().eq(Payment::getBillId, id));
    }

    @Transactional
    public void collect(PaymentDTO dto) {
        Bill b = billMapper.selectById(dto.getBillId());
        if (b == null) throw new BusinessException("账单不存在");
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("收款金额必须大于0");
        }
        BigDecimal debt = b.getAmount().subtract(b.getPaidAmount());
        if (dto.getAmount().compareTo(debt) > 0) {
            throw new BusinessException("收款金额不能超过当前欠款");
        }
        BigDecimal newPaid = b.getPaidAmount().add(dto.getAmount());
        b.setPaidAmount(newPaid);
        b.setStatus(newPaid.compareTo(b.getAmount()) >= 0 ? 2 : 1);
        billMapper.updateById(b);
        Payment pm = new Payment();
        pm.setBillId(dto.getBillId());
        pm.setAmount(dto.getAmount());
        pm.setPayType(dto.getPayType() != null ? dto.getPayType() : 1);
        pm.setPayTime(dto.getPayTime() != null ? dto.getPayTime() : LocalDateTime.now());
        try { pm.setCollector(SecurityContext.currentUsername()); } catch (Exception e) { pm.setCollector("系统"); }
        pm.setRemark(dto.getRemark());
        paymentMapper.insert(pm);
    }

    public IPage<Payment> paymentPage(long pn, long ps, String billNo, Long buildingId, Long roomId, String tenantName) {
        return paymentMapper.selectPaymentPage(new Page<>(pn, ps), billNo, buildingId, roomId, tenantName);
    }

    public List<Bill> overdueBills() {
        return billMapper.selectOverdueBills();
    }

    @Transactional
    public void toggleOverdue(Long id) {
        Bill b = billMapper.selectById(id);
        if (b == null) throw new BusinessException("账单不存在");
        if (b.getStatus() != null && b.getStatus() == 3) {
            b.setStatus(restoreStatus(b));
        } else {
            if (b.getStatus() != null && b.getStatus() == 2) {
                throw new BusinessException("已付账单不能标记逾期");
            }
            b.setStatus(3);
        }
        billMapper.updateById(b);
    }

    private int restoreStatus(Bill b) {
        if (b.getPaidAmount() != null && b.getAmount() != null && b.getPaidAmount().compareTo(b.getAmount()) >= 0) return 2;
        if (b.getPaidAmount() != null && b.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) return 1;
        return 0;
    }

    public BigDecimal totalIncome() { return billMapper.sumPaidAmount(); }
    public List<Map<String,Object>> monthlyIncome(int months) { return billMapper.monthlyIncome(months); }

    public int generateMonthlyBills(String billPeriod, Long buildingId) {
        if (buildingId == null) {
            throw new BusinessException("请选择楼栋");
        }
        String period = (billPeriod == null || billPeriod.trim().isEmpty())
                ? LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
                : billPeriod.trim();
        int generated = 0;
        LocalDate dueDate = LocalDate.now().withDayOfMonth(1);
        try {
            if (period != null && period.matches("\\d{4}-\\d{2}")) {
                dueDate = LocalDate.of(Integer.parseInt(period.substring(0, 4)), Integer.parseInt(period.substring(5, 7)), 1)
                        .plusMonths(1);
            }
        } catch (Exception ignored) {
            dueDate = LocalDate.now().plusMonths(1).withDayOfMonth(1);
        }
        List<Room> rooms = roomMapper.selectList(new LambdaQueryWrapper<Room>().eq(Room::getBuildingId, buildingId));
        if (rooms.isEmpty()) return 0;
        Set<Long> roomIds = rooms.stream().map(Room::getId).collect(Collectors.toSet());
        List<Contract> contracts = contractMapper.selectList(new LambdaQueryWrapper<Contract>()
                .eq(Contract::getStatus, 1)
                .in(Contract::getRoomId, roomIds));
        for (Contract c : contracts) {
            BigDecimal amount = calculateBillAmount(c.getRoomId(), period, c.getMonthlyRent());
            Bill existing = billMapper.selectOne(new LambdaQueryWrapper<Bill>()
                    .eq(Bill::getRoomId, c.getRoomId())
                    .eq(Bill::getBillPeriod, period));
            if (existing == null) {
                Bill b = new Bill();
                b.setBillNo(genNo()); b.setContractId(c.getId()); b.setTenantId(c.getTenantId()); b.setRoomId(c.getRoomId());
                b.setBillPeriod(period); b.setAmount(amount); b.setPaidAmount(BigDecimal.ZERO);
                b.setBillType(1); b.setDueDate(dueDate); b.setStatus(0);
                billMapper.insert(b);
                generated++;
            } else {
                existing.setContractId(c.getId());
                existing.setTenantId(c.getTenantId());
                existing.setAmount(amount);
                existing.setDueDate(dueDate);
                if (existing.getPaidAmount() == null) existing.setPaidAmount(BigDecimal.ZERO);
                if (existing.getPaidAmount().compareTo(amount) >= 0) {
                    existing.setStatus(2);
                } else if (existing.getPaidAmount().compareTo(BigDecimal.ZERO) > 0) {
                    existing.setStatus(1);
                } else if (existing.getStatus() != null && existing.getStatus() == 3) {
                    existing.setStatus(3);
                } else {
                    existing.setStatus(0);
                }
                billMapper.updateById(existing);
                generated++;
            }
        }
        return generated;
    }

    private BigDecimal calculateBillAmount(Long roomId, String period, BigDecimal rent) {
        BigDecimal total = rent == null ? BigDecimal.ZERO : rent;
        List<MeterReading> meters = meterReadingMapper.selectList(new LambdaQueryWrapper<MeterReading>()
                .eq(MeterReading::getRoomId, roomId)
                .eq(MeterReading::getPeriod, period));
        for (MeterReading meter : meters) {
            if (meter.getAmount() != null) total = total.add(meter.getAmount());
        }
        List<Fee> fees = feeMapper.selectList(new LambdaQueryWrapper<Fee>()
                .eq(Fee::getRoomId, roomId)
                .eq(Fee::getPeriod, period));
        for (Fee fee : fees) {
            if (fee.getAmount() != null) total = total.add(fee.getAmount());
        }
        return total;
    }

    private void fillBillDetails(List<Bill> bills) {
        if (bills == null || bills.isEmpty()) return;
        Set<Long> contractIds = bills.stream()
                .map(Bill::getContractId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, Contract> contracts = contractIds.isEmpty() ? Map.of()
                : contractMapper.selectBatchIds(contractIds).stream()
                .collect(Collectors.toMap(Contract::getId, c -> c, (a, b) -> a));
        for (Bill bill : bills) {
            Contract contract = bill.getContractId() == null ? null : contracts.get(bill.getContractId());
            List<MeterReading> meters = listMeterReadings(bill.getRoomId(), bill.getBillPeriod());
            List<Fee> fees = listFees(bill.getRoomId(), bill.getBillPeriod());
            bill.setMeterReadings(meters);
            bill.setFees(fees);
            bill.setDetails(buildBillDetails(contract, meters, fees));
        }
    }

    private List<MeterReading> listMeterReadings(Long roomId, String period) {
        if (roomId == null || period == null) return List.of();
        return meterReadingMapper.selectList(new LambdaQueryWrapper<MeterReading>()
                .eq(MeterReading::getRoomId, roomId)
                .eq(MeterReading::getPeriod, period)
                .orderByAsc(MeterReading::getMeterType));
    }

    private List<Fee> listFees(Long roomId, String period) {
        if (roomId == null || period == null) return List.of();
        return feeMapper.selectList(new LambdaQueryWrapper<Fee>()
                .eq(Fee::getRoomId, roomId)
                .eq(Fee::getPeriod, period)
                .orderByAsc(Fee::getId));
    }

    private List<BillDetail> buildBillDetails(Contract contract, List<MeterReading> meters, List<Fee> fees) {
        List<BillDetail> details = new ArrayList<>();
        BigDecimal rent = contract != null && contract.getMonthlyRent() != null
                ? contract.getMonthlyRent()
                : BigDecimal.ZERO;
        if (rent.compareTo(BigDecimal.ZERO) != 0) {
            details.add(new BillDetail("RENT", "租金", rent));
        }

        Map<String, BigDecimal> amountMap = new LinkedHashMap<>();
        for (MeterReading meter : meters) {
            mergeAmount(amountMap, meterName(meter.getMeterType()), meter.getAmount());
        }
        for (Fee fee : fees) {
            mergeAmount(amountMap, fee.getFeeType(), fee.getAmount());
        }
        for (String name : List.of("水费", "电费", "燃气费", "物业费", "网络费", "停车费")) {
            BigDecimal amount = amountMap.remove(name);
            if (amount != null && amount.compareTo(BigDecimal.ZERO) != 0) {
                details.add(new BillDetail("FEE", name, amount));
            }
        }
        for (Map.Entry<String, BigDecimal> entry : amountMap.entrySet()) {
            if (entry.getValue() != null && entry.getValue().compareTo(BigDecimal.ZERO) != 0) {
                details.add(new BillDetail("FEE", entry.getKey(), entry.getValue()));
            }
        }
        return details;
    }

    private void mergeAmount(Map<String, BigDecimal> map, String name, BigDecimal amount) {
        if (name == null || name.isBlank() || amount == null) return;
        map.merge(name, amount, BigDecimal::add);
    }

    private String meterName(Integer meterType) {
        if (meterType == null) return "";
        return switch (meterType) {
            case 1 -> "水费";
            case 2 -> "电费";
            case 3 -> "燃气费";
            default -> "其他抄表";
        };
    }

    private String genNo() { return "ZD" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%04d", ThreadLocalRandom.current().nextInt(1,10000)); }
}
