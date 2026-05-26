package com.dmcf.deliverysystem.driver.service;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.data.driver.CreateDriverRequest;
import com.dmcf.deliverysystem.driver.entity.Driver;
import com.dmcf.deliverysystem.driver.repository.DriverRepository;

import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class DriverService {
    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<Driver> findAllDrivers() {
        return this.driverRepository.findAll();
    }

    public Driver findByDriverId(Integer driverId) {
        return this.driverRepository.findById(driverId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Driver with ID: " + driverId + "not found."));
    }

    public Driver createDriver(CreateDriverRequest request) {
        Driver driver = new Driver();

        driver.setName(request.getName());
        driver.setEmail(request.getEmail());
        driver.setPhone(request.getPhone());
        driver.setRegion(request.getRegion());

        return driverRepository.save(driver);
    }

    public void importDriversFromCsv(InputStream inputStream) throws IOException {
        List<Driver> drivers = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            int lineIndex = 1;
            boolean isHeader = true; // assuming we have a header, see drivers_small.csv

            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                // CSV, comma separated, split by token ','
                String[] info = line.split(",");

                if (info.length == 5) {
                    Driver driver = new Driver();
                    //skip id
                    driver.setName(info[1].trim());
                    driver.setPhone(info[2].trim());
                    driver.setEmail(info[3].trim());

                    String regionStr = info[4].trim().toUpperCase();  // Convert to uppercase
                    DriverRegion region = DriverRegion.valueOf(regionStr);
                    driver.setRegion(region);

                    drivers.add(driver);

                    lineIndex++;
                } else {
                    throw new IllegalArgumentException("CSV has incomplete data at: " + lineIndex);
                }
            }
        }

        driverRepository.saveAll(drivers);
    }
}
