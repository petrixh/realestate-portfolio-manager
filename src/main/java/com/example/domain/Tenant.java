package com.example.domain;

import java.time.LocalDate;

public class Tenant {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String businessType;
    private LocalDate createdDate;

    public Tenant() {}

    public Tenant(String name, String email, String phone, String businessType) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.businessType = businessType;
        this.createdDate = LocalDate.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }
    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
}
