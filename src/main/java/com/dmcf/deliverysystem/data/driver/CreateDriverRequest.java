package com.dmcf.deliverysystem.data.driver;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateDriverRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    // could do regex for valid email, going for simplicity
    private String email;

    @NotBlank(message = "Phone Number is required")
    // again could do regex for phone, simplicity
    private String phone;

    @NotNull(message = "Region is required. <NORTH/SOUTH/EAST/WEST>")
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
