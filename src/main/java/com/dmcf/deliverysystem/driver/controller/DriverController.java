package com.dmcf.deliverysystem.driver.controller;

import com.dmcf.deliverysystem.driver.entity.Driver;
import com.dmcf.deliverysystem.data.driver.CreateDriverRequest;
import com.dmcf.deliverysystem.driver.service.DriverService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
    public Driver findOne(
            @PathVariable @Min(1) Integer driverId
    ) {
        return this.driverService.findByDriverId(driverId);
    }

    @PostMapping("/drivers")
    public Driver createOne(
            @Valid @RequestBody CreateDriverRequest newDriverRequest
    ) {
        return driverService.createDriver(newDriverRequest);
    }

    @PostMapping("/drivers/import")
    public String importDrivers(@RequestParam("file") MultipartFile file) throws IOException {
        // Edge cases - empty, not a CSV - throw error
        if (file.isEmpty()) {
            throw new IOException("Error: File is empty");
        }

        String fileExt = file.getContentType();
        if (fileExt == null || !fileExt.equals("text/csv")) {
            throw new IOException("Error: File is not a CSV");
        }

        // TODO: what if missing data within CSV file? too big file? no data?

        // Wrap in try catch so errors can be displayed
        try {
            driverService.importDriversFromCsv(file.getInputStream());

            return "Drivers imported successfully";
        } catch (Exception exc) {
            throw new IOException("Error importing drivers, error: " + exc.getMessage());
        }
    }
}
