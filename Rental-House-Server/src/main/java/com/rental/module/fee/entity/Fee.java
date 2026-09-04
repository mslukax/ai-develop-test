package com.rental.module.fee.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;
import java.math.BigDecimal;

@TableName("biz_fee")
public class Fee extends BaseEntity {
    private Long id; private Long roomId; private String feeType;
    private String period; private BigDecimal amount; private Integer status; private String remark;
    @TableField(exist = false) private Long buildingId;
    @TableField(exist = false) private String buildingName;
    @TableField(exist = false) private String roomNo;

    public Long getId() { return id; } public void setId(Long v) { this.id = v; }
    public Long getRoomId() { return roomId; } public void setRoomId(Long v) { this.roomId = v; }
    public String getFeeType() { return feeType; } public void setFeeType(String v) { this.feeType = v; }
    public String getPeriod() { return period; } public void setPeriod(String v) { this.period = v; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal v) { this.amount = v; }
    public Integer getStatus() { return status; } public void setStatus(Integer v) { this.status = v; }
    public String getRemark() { return remark; } public void setRemark(String v) { this.remark = v; }
    public Long getBuildingId() { return buildingId; } public void setBuildingId(Long v) { this.buildingId = v; }
    public String getBuildingName() { return buildingName; } public void setBuildingName(String v) { this.buildingName = v; }
    public String getRoomNo() { return roomNo; } public void setRoomNo(String v) { this.roomNo = v; }
}
