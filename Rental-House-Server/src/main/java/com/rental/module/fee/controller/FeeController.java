package com.rental.module.fee.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rental.common.api.PageResult;
import com.rental.common.api.Result;
import com.rental.module.fee.entity.Fee;
import com.rental.module.fee.entity.MeterReading;
import com.rental.module.fee.service.FeeService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/fee")
public class FeeController {
    private final FeeService feeService;
    public FeeController(FeeService s) { this.feeService = s; }

    // Fee
    @GetMapping("/page")
    public Result<PageResult<Fee>> feePage(@RequestParam(defaultValue="1") long pageNum, @RequestParam(defaultValue="10") long pageSize,
                                            @RequestParam(required=false) String feeType, @RequestParam(required=false) Integer status,
                                            @RequestParam(required=false) String period, @RequestParam(required=false) Long buildingId,
                                            @RequestParam(required=false) Long roomId) {
        return Result.success(PageResult.of(feeService.feePage(pageNum, pageSize, feeType, status, period, buildingId, roomId)));
    }
    @PostMapping public Result<Void> saveFee(@RequestBody Fee f) { feeService.saveFee(f); return Result.success(); }
    @PostMapping("/batch") public Result<Void> saveFees(@RequestBody List<Fee> fees) { feeService.saveFees(fees); return Result.success(); }
    @PutMapping public Result<Void> updateFee(@RequestBody Fee f) { feeService.updateFee(f); return Result.success(); }
    @PutMapping("/batch") public Result<Void> updateFees(@RequestBody List<Fee> fees) { feeService.updateFees(fees); return Result.success(); }
    @DeleteMapping("/{id}") public Result<Void> deleteFee(@PathVariable Long id) { feeService.deleteFee(id); return Result.success(); }

    // Meter reading
    @GetMapping("/meter/page")
    public Result<PageResult<MeterReading>> meterPage(@RequestParam(defaultValue="1") long pageNum, @RequestParam(defaultValue="10") long pageSize,
                                                       @RequestParam(required=false) Integer meterType, @RequestParam(required=false) String period,
                                                       @RequestParam(required=false) Long buildingId, @RequestParam(required=false) Long roomId) {
        return Result.success(PageResult.of(feeService.meterPage(pageNum, pageSize, meterType, period, buildingId, roomId)));
    }
    @PostMapping("/meter") public Result<Void> saveMeter(@RequestBody MeterReading r) { feeService.saveMeterReading(r); return Result.success(); }
    @PostMapping("/meter/batch") public Result<Void> saveMeters(@RequestBody List<MeterReading> r) { feeService.saveMeterReadings(r); return Result.success(); }
    @PutMapping("/meter/batch") public Result<Void> updateMeters(@RequestBody List<MeterReading> r) { feeService.updateMeterReadings(r); return Result.success(); }
    @DeleteMapping("/meter/{id}") public Result<Void> deleteMeter(@PathVariable Long id) { feeService.deleteMeterReading(id); return Result.success(); }
}
