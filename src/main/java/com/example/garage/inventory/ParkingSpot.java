package com.example.garage.inventory;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"floor", "bay", "spotNumber"}))
public class ParkingSpot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int floor;
    private String bay;
    private int spotNumber;
    @Enumerated(EnumType.STRING)
    private SpotStatus status = SpotStatus.AVAILABLE;
    @Version
    private long version; // optimistic lock: stops double booking

    protected ParkingSpot() {}

    public ParkingSpot(int floor, String bay, int spotNumber) {
        move(floor, bay, spotNumber);
    }

    public void move(int floor, String bay, int spotNumber) {
        this.floor = floor;
        this.bay = bay;
        this.spotNumber = spotNumber;
    }

    public Long getId() { return id; }
    public int getFloor() { return floor; }
    public String getBay() { return bay; }
    public int getSpotNumber() { return spotNumber; }
    public SpotStatus getStatus() { return status; }
    public void setStatus(SpotStatus status) { this.status = status; }
}
