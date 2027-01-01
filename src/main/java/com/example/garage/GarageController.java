package com.example.garage;

import com.example.garage.inventory.InventoryService;
import com.example.garage.inventory.ParkingSpot;
import com.example.garage.inventory.SpotStatus;
import com.example.garage.session.ParkingSession;
import com.example.garage.session.SessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class GarageController {
    record SpotRequest(@Min(1) int floor, @NotBlank String bay, @Min(1) int spotNumber, SpotStatus status) {}
    record CheckInRequest(@NotBlank @Size(max = 15) String licensePlate, Long spotId) {}
    record CheckOutRequest(@NotBlank @Size(max = 15) String licensePlate) {}

    private final InventoryService inventory;
    private final SessionService sessions;

    public GarageController(InventoryService inventory, SessionService sessions) {
        this.inventory = inventory;
        this.sessions = sessions;
    }

    @GetMapping("/spots")
    List<ParkingSpot> spots(@RequestParam(required = false) SpotStatus status) {
        return inventory.list(status);
    }

    @PostMapping("/spots")
    @ResponseStatus(HttpStatus.CREATED)
    ParkingSpot create(@Valid @RequestBody SpotRequest r) {
        return inventory.create(r.floor(), r.bay(), r.spotNumber());
    }

    @PutMapping("/spots/{id}")
    ParkingSpot update(@PathVariable Long id, @Valid @RequestBody SpotRequest r) {
        return inventory.update(id, r.floor(), r.bay(), r.spotNumber(), r.status());
    }

    @DeleteMapping("/spots/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        inventory.delete(id);
    }

    @GetMapping("/sessions/active")
    List<ParkingSession> active() {
        return sessions.activeSessions();
    }

    @PostMapping("/check-ins")
    @ResponseStatus(HttpStatus.CREATED)
    ParkingSession checkIn(@Valid @RequestBody CheckInRequest r) {
        return sessions.checkIn(r.licensePlate(), r.spotId());
    }

    @PostMapping("/check-outs")
    ParkingSession checkOut(@Valid @RequestBody CheckOutRequest r) {
        return sessions.checkOut(r.licensePlate());
    }
}