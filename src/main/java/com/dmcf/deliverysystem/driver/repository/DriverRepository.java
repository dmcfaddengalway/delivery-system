package com.dmcf.deliverysystem.driver.repository;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.driver.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Integer> {

    Driver findDriverById(Integer id);

    Driver findDriversByRegion(DriverRegion region);

    List<Driver> findAll();
}
