package com.dmcf.deliverysystem.driver.controller;

import com.dmcf.deliverysystem.driver.model.Driver;
import com.dmcf.deliverysystem.driver.service.CreateDriverRequest;
import com.dmcf.deliverysystem.driver.service.DriverService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping("/drivers")
    public List<Driver> findAll() {
        return driverService.findAllDrivers();
    }

    @GetMapping("/drivers/{driverId}")
    public Driver findOne(@PathVariable Integer driverId) {
        return this.driverService.findByDriverId(driverId);
    }

    @PostMapping("/drivers")
    public Driver createOne(@RequestBody CreateDriverRequest newDriverRequest) {
        return driverService.createIndividualDriver(newDriverRequest);
    }

    @PostMapping("/drivers/import")
    public String importDrivers(@RequestParam("file") MultipartFile file) throws IOException {
        // Edge cases - empty, not a CSV, missing - throw error
        if (file.isEmpty()) {
            return "Error: File is empty";
        }

        if (!file.getOriginalFilename().endsWith(".csv")) {
            return "Error: File is not a CSV";
        }

        // Wrap in try catch so errors can be displayed
        try {
            driverService.importDriversFromCsv(file.getInputStream());

            return "Drivers imported successfully";
        } catch (Error error) {
            return "Drivers couldnt be imported, error: " + error.getMessage();
        }
    }
}
