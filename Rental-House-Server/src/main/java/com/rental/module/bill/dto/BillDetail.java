package com.rental.module.bill.dto;

import java.math.BigDecimal;

public class BillDetail {
    private String type;
    private String name;
    private BigDecimal amount;

    public BillDetail() {}

    public BillDetail(String type, String name, BigDecimal amount) {
        this.type = type;
        this.name = name;
        this.amount = amount;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
