package com.example.garage.inventory;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class InventoryService implements Inventory {
    private final SpotRepository spots;
    private final SpotUsage usage;

    public InventoryService(SpotRepository spots, SpotUsage usage) {
        this.spots = spots;
        this.usage = usage;
    }

    public List<ParkingSpot> list(SpotStatus status) {
        return status == null ? spots.findAllSorted() : spots.findByStatusSorted(status);
    }

    public ParkingSpot create(int floor, String bay, int number) {
        return spots.saveAndFlush(new ParkingSpot(floor, bay, number));
    }

    public ParkingSpot update(Long id, int floor, String bay, int number, SpotStatus status) {
        ParkingSpot spot = find(id);
        if (status != null && status != spot.getStatus()) {
            requireUnused(id);
            spot.setStatus(status);
        }
        spot.move(floor, bay, number);
        return spots.saveAndFlush(spot);
    }

    public void delete(Long id) {
        ParkingSpot spot = find(id);
        requireUnused(id);
        spots.delete(spot);
    }

    @Override
    public Long occupy(Long spotId) {
        ParkingSpot spot = spotId != null ? find(spotId)
                : spots.findFirstByStatusSorted(SpotStatus.AVAILABLE)
                        .orElseThrow(() -> conflict("The garage is full"));
        if (spot.getStatus() != SpotStatus.AVAILABLE) throw conflict("That spot is occupied");
        spot.setStatus(SpotStatus.OCCUPIED);
        return spot.getId();
    }

    @Override
    public void release(Long spotId) {
        find(spotId).setStatus(SpotStatus.AVAILABLE);
    }

    private ParkingSpot find(Long id) {
        return spots.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Spot not found"));
    }

    private void requireUnused(Long id) {
        if (usage.isInUse(id)) throw conflict("A car is parked there. Check it out first");
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}