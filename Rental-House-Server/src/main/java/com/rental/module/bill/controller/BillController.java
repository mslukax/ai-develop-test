package com.rental.module.bill.controller;

import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.bill.dto.PaymentDTO;
import com.rental.module.bill.entity.Bill;
import com.rental.module.bill.entity.Payment;
import com.rental.module.bill.service.BillService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/bill")
public class BillController {
    private final BillService billService;
    public BillController(BillService s) { this.billService = s; }

    @GetMapping("/page")
    public Result<PageResult<Bill>> page(@RequestParam(defaultValue="1") long pageNum, @RequestParam(defaultValue="10") long pageSize,
                                         @RequestParam(required=false) Integer status, @RequestParam(required=false) Integer billType,
                                         @RequestParam(required=false) String tenantName, @RequestParam(required=false) String billPeriod,
                                         @RequestParam(required=false) Long buildingId, @RequestParam(required=false) Long roomId) {
        return Result.success(PageResult.of(billService.page(pageNum, pageSize, status, billType, tenantName, billPeriod, buildingId, roomId)));
    }
    @GetMapping("/{id}") public Result<Bill> get(@PathVariable Long id) { return Result.success(billService.getById(id)); }
    @PostMapping public Result<Void> save(@RequestBody Bill b) { billService.save(b); return Result.success(); }
    @PutMapping public Result<Void> update(@RequestBody Bill b) { billService.update(b); return Result.success(); }
    @DeleteMapping("/{id}") public Result<Void> delete(@PathVariable Long id) { billService.delete(id); return Result.success(); }
    @PostMapping("/collect") public Result<Void> collect(@Valid @RequestBody PaymentDTO dto) { billService.collect(dto); return Result.success(); }
    @GetMapping("/payment/page") public Result<PageResult<Payment>> paymentPage(@RequestParam(defaultValue="1") long pageNum, @RequestParam(defaultValue="10") long pageSize,
                                                                               @RequestParam(required=false) String billNo, @RequestParam(required=false) Long buildingId,
                                                                               @RequestParam(required=false) Long roomId, @RequestParam(required=false) String tenantName) {
        return Result.success(PageResult.of(billService.paymentPage(pageNum, pageSize, billNo, buildingId, roomId, tenantName)));
    }
    @GetMapping("/overdue") public Result<List<Bill>> overdue() { return Result.success(billService.overdueBills()); }
    @PutMapping("/overdue/{id}") public Result<Void> toggleOverdue(@PathVariable Long id) { billService.toggleOverdue(id); return Result.success(); }
    @GetMapping("/income") public Result<BigDecimal> income() { return Result.success(billService.totalIncome()); }
    @GetMapping("/monthly-income") public Result<List> monthlyIncome(@RequestParam(defaultValue="12") int months) { return Result.success(billService.monthlyIncome(months)); }
    @PostMapping("/generate") public Result<Integer> generate(@RequestParam(required = false) String billPeriod, @RequestParam(required = false) Long buildingId) { return Result.success(billService.generateMonthlyBills(billPeriod, buildingId)); }
}
