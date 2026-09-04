package com.rental.module.bill.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("biz_payment")
public class Payment extends BaseEntity {
    private Long id;
    private Long billId;
    private BigDecimal amount;
    private Integer payType;
    private LocalDateTime payTime;
    private String collector;
    private String remark;

    @TableField(exist = false)
    private Long buildingId;
    @TableField(exist = false)
    private String buildingName;
    @TableField(exist = false)
    private String billNo;
    @TableField(exist = false)
    private String tenantName;
    @TableField(exist = false)
    private String roomNo;

    public Long getId() { return id; } public void setId(Long v) { this.id = v; }
    public Long getBillId() { return billId; } public void setBillId(Long v) { this.billId = v; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal v) { this.amount = v; }
    public Integer getPayType() { return payType; } public void setPayType(Integer v) { this.payType = v; }
    public LocalDateTime getPayTime() { return payTime; } public void setPayTime(LocalDateTime v) { this.payTime = v; }
    public String getCollector() { return collector; } public void setCollector(String v) { this.collector = v; }
    public String getRemark() { return remark; } public void setRemark(String v) { this.remark = v; }
    public Long getBuildingId() { return buildingId; } public void setBuildingId(Long v) { this.buildingId = v; }
    public String getBuildingName() { return buildingName; } public void setBuildingName(String v) { this.buildingName = v; }
    public String getBillNo() { return billNo; } public void setBillNo(String v) { this.billNo = v; }
    public String getTenantName() { return tenantName; } public void setTenantName(String v) { this.tenantName = v; }
    public String getRoomNo() { return roomNo; } public void setRoomNo(String v) { this.roomNo = v; }
}
