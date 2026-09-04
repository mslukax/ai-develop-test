package com.rental.module.contract.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;

@TableName("biz_contract")
public class Contract extends BaseEntity {
    private Long id;
    private String contractNo;
    private Long tenantId;
    private Long roomId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal monthlyRent;
    private BigDecimal deposit;
    private Integer payType;
    private Integer status;
    private String signImg;
    private String remark;

    @TableField(exist = false)
    private String tenantName;
    @TableField(exist = false)
    private Long buildingId;
    @TableField(exist = false)
    private String roomNo;
    @TableField(exist = false)
    private String buildingName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContractNo() { return contractNo; }
    public void setContractNo(String s) { this.contractNo = s; }
    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long v) { this.tenantId = v; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long v) { this.roomId = v; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate v) { this.startDate = v; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate v) { this.endDate = v; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal v) { this.monthlyRent = v; }
    public BigDecimal getDeposit() { return deposit; }
    public void setDeposit(BigDecimal v) { this.deposit = v; }
    public Integer getPayType() { return payType; }
    public void setPayType(Integer v) { this.payType = v; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer v) { this.status = v; }
    public String getSignImg() { return signImg; }
    public void setSignImg(String v) { this.signImg = v; }
    public String getRemark() { return remark; }
    public void setRemark(String v) { this.remark = v; }
    public String getTenantName() { return tenantName; }
    public void setTenantName(String v) { this.tenantName = v; }
    public Long getBuildingId() { return buildingId; }
    public void setBuildingId(Long v) { this.buildingId = v; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String v) { this.roomNo = v; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String v) { this.buildingName = v; }
}
