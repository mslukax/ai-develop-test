package com.rental.module.bill.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDTO {
    @NotNull
    private Long billId;
    @NotNull
    private BigDecimal amount;
    private Integer payType;
    private LocalDateTime payTime;
    private String remark;

    public Long getBillId() { return billId; } public void setBillId(Long v) { this.billId = v; }
    public BigDecimal getAmount() { return amount; } public void setAmount(BigDecimal v) { this.amount = v; }
    public Integer getPayType() { return payType; } public void setPayType(Integer v) { this.payType = v; }
    public LocalDateTime getPayTime() { return payTime; } public void setPayTime(LocalDateTime v) { this.payTime = v; }
    public String getRemark() { return remark; } public void setRemark(String v) { this.remark = v; }
}