package com.rental.module.stats.controller;

import com.rental.common.api.Result;
import com.rental.module.bill.service.BillService;
import com.rental.module.contract.service.ContractService;
import com.rental.module.house.service.RoomService;
import com.rental.module.stats.dto.StatsDTO;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/stats")
public class StatsController {
    private final RoomService roomService;
    private final ContractService contractService;
    private final BillService billService;
    public StatsController(RoomService rs, ContractService cs, BillService bs) { this.roomService = rs; this.contractService = cs; this.billService = bs; }

    @GetMapping("/dashboard")
    public Result<StatsDTO> dashboard() {
        StatsDTO dto = new StatsDTO();

        // Room stats
        long total = roomService.totalCount();
        long rented = roomService.countByStatus(1);
        long vacant = roomService.countByStatus(0);
        long cleaning = roomService.countByStatus(2);
        long repair = roomService.countByStatus(3);
        StatsDTO.RoomStats rs = new StatsDTO.RoomStats();
        rs.setTotal(total); rs.setRented(rented); rs.setVacant(vacant);
        rs.setCleaning(cleaning); rs.setRepair(repair);
        rs.setVacancyRate(total > 0 ? Math.round((vacant * 1000.0 / total)) / 10.0 : 0);
        dto.setRoomStats(rs);

        // Income stats
        BigDecimal totalIncome = billService.totalIncome();
        String thisMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String lastMonth = LocalDate.now().minusMonths(1).format(DateTimeFormatter.ofPattern("yyyy-MM"));
        StatsDTO.IncomeStats is = new StatsDTO.IncomeStats();
        is.setTotalIncome(totalIncome);

        // Monthly income for chart
        List<Map<String,Object>> monthlyIncome = billService.monthlyIncome(12);
        dto.setMonthlyIncome(monthlyIncome);

        // Overdue ranking (top 10 from overdue bills)
        var overdueBills = billService.overdueBills();
        List<Map<String,Object>> overdueRanking = new ArrayList<>();
        for (var b : overdueBills) {
            if (overdueRanking.size() >= 10) break;
            Map<String,Object> m = new HashMap<>();
            m.put("tenantName", b.getTenantName());
            m.put("roomNo", b.getRoomNo());
            m.put("amount", b.getAmount());
            m.put("paidAmount", b.getPaidAmount());
            m.put("debt", b.getAmount().subtract(b.getPaidAmount()));
            m.put("billPeriod", b.getBillPeriod());
            overdueRanking.add(m);
        }
        dto.setOverdueRanking(overdueRanking);

        // Contract expiry
        List<Map<String,Object>> expiryList = new ArrayList<>();
        var expiring = contractService.expiringSoon(30);
        for (var c : expiring) {
            Map<String,Object> m = new HashMap<>();
            m.put("contractNo", c.getContractNo());
            m.put("tenantName", c.getTenantName());
            m.put("roomNo", c.getRoomNo());
            m.put("endDate", c.getEndDate());
            expiryList.add(m);
        }
        dto.setContractExpiry(expiryList);

        dto.setIncomeStats(is);
        return Result.success(dto);
    }
}