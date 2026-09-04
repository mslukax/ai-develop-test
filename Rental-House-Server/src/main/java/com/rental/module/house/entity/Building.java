package com.rental.module.house.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;

@TableName("biz_building")
public class Building extends BaseEntity {
    private Long id;
    private String name;
    private String address;
    private Integer floors;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Integer getFloors() { return floors; }
    public void setFloors(Integer floors) { this.floors = floors; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}