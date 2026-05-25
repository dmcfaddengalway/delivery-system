package com.dmcf.deliverysystem.driver.controller;

import com.dmcf.deliverysystem.driver.entity.Driver;
import com.dmcf.deliverysystem.data.requests.CreateDriverRequest;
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

    // I used these APIs first to validate my database was connected and mapping
    // was correct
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
            throw new IOException("Error: File is empty");
        }

        if (!file.getOriginalFilename().endsWith(".csv")) {
            throw new IOException("Error: File is not a CSV");
        }

        // TODO: what if missing data within CSV file?

        // Wrap in try catch so errors can be displayed
        try {
            driverService.importDriversFromCsv(file.getInputStream());

            return "Drivers imported successfully";
        } catch (Error error) {
            throw new IOException("Error importing drivers, error: " + error.getMessage());
        }
    }
}
