package com.rental.module.fee.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("biz_meter_reading")
public class MeterReading extends BaseEntity {
    private Long id; private Long roomId; private Integer meterType;
    private BigDecimal lastReading; private BigDecimal currentReading;
    private BigDecimal meterThreshold; private BigDecimal usageAmount; private BigDecimal unitPrice; private BigDecimal amount;
    private String period; private LocalDate readingDate;
    @TableField(exist = false) private Long buildingId;
    @TableField(exist = false) private String buildingName;
    @TableField(exist = false) private String roomNo;

    public Long getId() { return id; } public void setId(Long v) { this.id = v; }
    public Long getRoomId() { return roomId; } public void setRoomId(Long v) { this.roomId = v; }
    public Integer getMeterType() { return meterType; } public void setMeterType(Integer v) { this.meterType = v; }
    public BigDecimal getLastReading() { return lastReading; } public void setLastReading(BigDecimal v) { this.lastReading = v; }
    public BigDecimal getCurrentReading() { return currentReading; } public void setCurrentReading(BigDecimal v) { this.currentReading = v; }
    public BigDecimal getMeterThreshold() { return meterThreshold; } public void setMeterThreshold(BigDecimal v) { this.meterThreshold = v; }
    public BigDecimal getUsageAmount() { return usageAmount; } public void setUsageAmount(BigDecimal v) { this.usageAmount = v; }
    public BigDecimal getUnitPrice() { return unitPrice; } public void setUnitPrice(BigDecimal v) { this.unitPrice = v; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal v) { this.amount = v; }
    public String getPeriod() { return period; } public void setPeriod(String v) { this.period = v; }
    public LocalDate getReadingDate() { return readingDate; } public void setReadingDate(LocalDate v) { this.readingDate = v; }
    public Long getBuildingId() { return buildingId; } public void setBuildingId(Long v) { this.buildingId = v; }
    public String getBuildingName() { return buildingName; } public void setBuildingName(String v) { this.buildingName = v; }
    public String getRoomNo() { return roomNo; } public void setRoomNo(String v) { this.roomNo = v; }
}
