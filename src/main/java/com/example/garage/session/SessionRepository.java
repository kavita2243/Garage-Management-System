package com.example.garage.session;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SessionRepository extends JpaRepository<ParkingSession, Long> {
    @Query("SELECT s FROM ParkingSession s WHERE s.activePlate = :plate")
    Optional<ParkingSession> findActiveByPlate(String plate);

    @Query("SELECT s FROM ParkingSession s WHERE s.checkOutAt IS NULL")
    List<ParkingSession> findActive();

    @Query("SELECT COUNT(s) > 0 FROM ParkingSession s "
         + "WHERE s.spotId = :spotId AND s.checkOutAt IS NULL")
    boolean hasActiveSession(Long spotId);
}
