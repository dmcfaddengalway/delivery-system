package com.dmcf.deliverysystem.driver;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.data.driver.CreateDriverRequest;
import com.dmcf.deliverysystem.driver.entity.Driver;
import com.dmcf.deliverysystem.driver.repository.DriverRepository;
import com.dmcf.deliverysystem.driver.service.DriverService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
// Ref: https://spring.io/guides/gs/testing-web
public class DriverTest {

    @Autowired
    private DriverService driverService;

    @Autowired
    private DriverRepository driverRepository;

    private Driver driver;
    private CreateDriverRequest createTestDriverRequest;

    @BeforeEach
    void createDriver() {
        Driver testDriver = new Driver();
        testDriver.setName("Sarah Spaghetti");
        testDriver.setPhone("0858844332");
        testDriver.setEmail("sspaghetti@penne.com");
        testDriver.setRegion(DriverRegion.WEST);

        createTestDriverRequest = new CreateDriverRequest();
        createTestDriverRequest.setName("Sarah Spaghetti");
        createTestDriverRequest.setPhone("0858844332");
        createTestDriverRequest.setEmail("sspaghetti@penne.com");
        createTestDriverRequest.setRegion(DriverRegion.WEST);
    }

    @Test
    void testValidDriverObject() {
        Driver firstDriver = driverService.createDriver(createTestDriverRequest);

        assertNotNull(firstDriver);

        assertEquals("Sarah Spaghetti", firstDriver.getName());
        assertEquals("0858844332", firstDriver.getPhone());
        assertEquals("sspaghetti@penne.com", firstDriver.getEmail());
        assertEquals(DriverRegion.WEST, firstDriver.getRegion());
    }

    @Test
    void testSaveDriver() {
        long oldDatabaseSize = driverRepository.count();

        driverService.createDriver(createTestDriverRequest);

        long newDatabaseSize = driverRepository.count();

        assertEquals(oldDatabaseSize + 1, newDatabaseSize);
    }
}
