package com.rental.module.tenant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.rental.common.entity.BaseEntity;

@TableName("biz_tenant")
public class Tenant extends BaseEntity {
    private Long id;
    private String name;
    private String phone;
    private String idCard;
    private Integer gender;
    private String occupation;
    private String emergencyContact;
    private String emergencyPhone;
    private String idCardImg;
    private Integer status;
    private String remark;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String contact) { this.emergencyContact = contact; }
    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String phone) { this.emergencyPhone = phone; }
    public String getIdCardImg() { return idCardImg; }
    public void setIdCardImg(String img) { this.idCardImg = img; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer st) { this.status = st; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}