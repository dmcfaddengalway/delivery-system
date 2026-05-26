package com.dmcf.deliverysystem.driver.repository;

import com.dmcf.deliverysystem.driver.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Integer> {

    // No need for findByDriverId, can use built in findById

    // Same no need for findAll, can use built in findAll
}
