package com.rental.module.repair.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("biz_repair_work_order")
public class RepairWorkOrder extends BaseEntity {
    private Long id;
    private String workOrderNo;
    private Long roomId;
    private Long tenantId;
    private String repairType;
    private Integer priority;
    private String description;
    private String handler;
    private Integer status;
    private BigDecimal cost;
    private String reportUser;
    private LocalDateTime finishTime;
    private String remark;

    @TableField(exist = false)
    private String roomNo;
    @TableField(exist = false)
    private String buildingName;
    @TableField(exist = false)
    private String tenantName;

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }
    public String getWorkOrderNo() { return workOrderNo; }
    public void setWorkOrderNo(String v) { this.workOrderNo = v; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long v) { this.roomId = v; }
    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long v) { this.tenantId = v; }
    public String getRepairType() { return repairType; }
    public void setRepairType(String v) { this.repairType = v; }
    public Integer getPriority() { return priority; }
    public void setPriority(Integer v) { this.priority = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public String getHandler() { return handler; }
    public void setHandler(String v) { this.handler = v; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer v) { this.status = v; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal v) { this.cost = v; }
    public String getReportUser() { return reportUser; }
    public void setReportUser(String v) { this.reportUser = v; }
    public LocalDateTime getFinishTime() { return finishTime; }
    public void setFinishTime(LocalDateTime v) { this.finishTime = v; }
    public String getRemark() { return remark; }
    public void setRemark(String v) { this.remark = v; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String v) { this.roomNo = v; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String v) { this.buildingName = v; }
    public String getTenantName() { return tenantName; }
    public void setTenantName(String v) { this.tenantName = v; }
}
