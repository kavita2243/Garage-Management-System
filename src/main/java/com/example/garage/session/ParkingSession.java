package com.example.garage.session;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class ParkingSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String licensePlate;
    private Long spotId;
    private Instant checkInAt;
    private Instant checkOutAt;
    @Column(unique = true)
    private String activePlate; // null once checked out, so a car can return

    protected ParkingSession() {}

    public ParkingSession(String plate, Long spotId) {
        this.licensePlate = plate;
        this.activePlate = plate;
        this.spotId = spotId;
        this.checkInAt = Instant.now();
    }

    public void close() {
        checkOutAt = Instant.now();
        activePlate = null;
    }

    public Long getId() { return id; }
    public String getLicensePlate() { return licensePlate; }
    public Long getSpotId() { return spotId; }
    public Instant getCheckInAt() { return checkInAt; }
    public Instant getCheckOutAt() { return checkOutAt; }
}
