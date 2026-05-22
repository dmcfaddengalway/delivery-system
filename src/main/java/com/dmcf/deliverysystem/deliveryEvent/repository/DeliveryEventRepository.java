package com.dmcf.deliverysystem.deliveryEvent.repository;

import com.dmcf.deliverysystem.common.constants.DriverRegion;
import com.dmcf.deliverysystem.deliveryEvent.model.DeliveryEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryEventRepository extends JpaRepository<DeliveryEvent, Long> {

    List<DeliveryEvent> findAll();

    @Query("SELECT d FROM DeliveryEvent d WHERE d.driverId = :driverId")
    List<DeliveryEvent> findByDriverId(Integer driverId);

    @Query("SELECT d FROM DeliveryEvent d WHERE d.driverId IN :driverIds")
    List<DeliveryEvent> findByDriverIds(List<Integer> driverIds);

    @Query("SELECT d FROM DeliveryEvent d " +
            "JOIN Driver dr ON d.driverId = dr.driverId " +
            "WHERE dr.region IN :regions")
    List<DeliveryEvent> findByRegions(List<DriverRegion> regions);

    @Query("SELECT d from DeliveryEvent d " +
            "JOIN Driver dr ON d.driverId = dr.driverId " +
            "WHERE d.driverId IN :driverIds AND dr.region IN :regions")
    List<DeliveryEvent> findByDriverIdsAndRegions(List<Integer> driverIds, List<DriverRegion> regions);
}
