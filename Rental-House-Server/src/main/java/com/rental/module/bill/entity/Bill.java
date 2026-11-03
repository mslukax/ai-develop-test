package com.rental.module.bill.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;
import com.rental.module.bill.dto.BillDetail;
import com.rental.module.fee.entity.Fee;
import com.rental.module.fee.entity.MeterReading;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@TableName("biz_bill")
public class Bill extends BaseEntity {
    private Long id;
    private String billNo;
    private Long contractId;
    private Long tenantId;
    private Long roomId;
    private String billPeriod;
    private BigDecimal amount;
    private BigDecimal paidAmount;
    private Integer billType;
    private LocalDate dueDate;
    private Integer status;
    private String remark;

    @TableField(exist = false)
    private Long buildingId;
    @TableField(exist = false)
    private String buildingName;
    @TableField(exist = false)
    private String tenantName;
    @TableField(exist = false)
    private String roomNo;
    @TableField(exist = false)
    private String contractNo;
    @TableField(exist = false)
    private List<BillDetail> details;
    @TableField(exist = false)
    private List<MeterReading> meterReadings;
    @TableField(exist = false)
    private List<Fee> fees;

    public Long getId() { return id; } public void setId(Long v) { this.id = v; }
    public String getBillNo() { return billNo; } public void setBillNo(String v) { this.billNo = v; }
    public Long getContractId() { return contractId; } public void setContractId(Long v) { this.contractId = v; }
    public Long getTenantId() { return tenantId; } public void setTenantId(Long v) { this.tenantId = v; }
    public Long getRoomId() { return roomId; } public void setRoomId(Long v) { this.roomId = v; }
    public String getBillPeriod() { return billPeriod; } public void setBillPeriod(String v) { this.billPeriod = v; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal v) { this.amount = v; }
    public BigDecimal getPaidAmount() { return paidAmount; } public void setPaidAmount(BigDecimal v) { this.paidAmount = v; }
    public Integer getBillType() { return billType; } public void setBillType(Integer v) { this.billType = v; }
    public LocalDate getDueDate() { return dueDate; } public void setDueDate(LocalDate v) { this.dueDate = v; }
    public Integer getStatus() { return status; } public void setStatus(Integer v) { this.status = v; }
    public String getRemark() { return remark; } public void setRemark(String v) { this.remark = v; }
    public Long getBuildingId() { return buildingId; } public void setBuildingId(Long v) { this.buildingId = v; }
    public String getBuildingName() { return buildingName; } public void setBuildingName(String v) { this.buildingName = v; }
    public String getTenantName() { return tenantName; } public void setTenantName(String v) { this.tenantName = v; }
    public String getRoomNo() { return roomNo; } public void setRoomNo(String v) { this.roomNo = v; }
    public String getContractNo() { return contractNo; } public void setContractNo(String v) { this.contractNo = v; }
    public List<BillDetail> getDetails() { return details; } public void setDetails(List<BillDetail> v) { this.details = v; }
    public List<MeterReading> getMeterReadings() { return meterReadings; } public void setMeterReadings(List<MeterReading> v) { this.meterReadings = v; }
    public List<Fee> getFees() { return fees; } public void setFees(List<Fee> v) { this.fees = v; }
}
