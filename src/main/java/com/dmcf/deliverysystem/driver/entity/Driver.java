package com.dmcf.deliverysystem.driver.entity;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import jakarta.persistence.*;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer driverId;

    private String name;
    private String phone;
    private String email;
    private DriverRegion region;

    public Driver(Integer driverId, String name, String phone, String email, DriverRegion region) {
        this.driverId = driverId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.region = region;
    }

    public Driver() {}

    // Getters & Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public DriverRegion getRegion() {
        return region;
    }

    public void setRegion(DriverRegion region) {
        this.region = region;
    }

    public Integer getId() {
        return driverId;
    }

    public void setId(Integer id) {
        this.driverId = id;
    }
}
