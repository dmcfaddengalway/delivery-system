package com.dmcf.deliverysystem.driver.service;

import com.dmcf.deliverysystem.common.constants.DriverRegion;

public class CreateDriverRequest {
    private String name;
    private String email;
    private String phone;
    private DriverRegion region;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public DriverRegion getRegion() {
        return region;
    }

    public void setRegion(DriverRegion region) {
        this.region = region;
    }
}
