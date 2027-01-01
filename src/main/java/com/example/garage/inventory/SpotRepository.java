package com.example.garage.inventory;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SpotRepository extends JpaRepository<ParkingSpot, Long> {
    @Query("SELECT s FROM ParkingSpot s ORDER BY s.floor, s.bay, s.spotNumber")
    List<ParkingSpot> findAllSorted();

    @Query("SELECT s FROM ParkingSpot s WHERE s.status = :status "
         + "ORDER BY s.floor, s.bay, s.spotNumber")
    List<ParkingSpot> findByStatusSorted(SpotStatus status);

    @Query("SELECT s FROM ParkingSpot s WHERE s.status = :status "
         + "ORDER BY s.floor, s.bay, s.spotNumber LIMIT 1")
    Optional<ParkingSpot> findFirstByStatusSorted(SpotStatus status);
}
