package com.example.garage.session;

import com.example.garage.inventory.Inventory;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class SessionService {
    private final SessionRepository sessions;
    private final Inventory inventory;

    public SessionService(SessionRepository sessions, Inventory inventory) {
        this.sessions = sessions;
        this.inventory = inventory;
    }

    public List<ParkingSession> activeSessions() { return sessions.findActive(); }

    public ParkingSession checkIn(String plate, Long spotId) {
        String normalized = normalize(plate);
        if (sessions.findActiveByPlate(normalized).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This car is already checked in");
        Long assigned = inventory.occupy(spotId);
        return sessions.saveAndFlush(new ParkingSession(normalized, assigned));
    }

    public ParkingSession checkOut(String plate) {
        ParkingSession session = sessions.findActiveByPlate(normalize(plate)).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This car is not checked in"));
        session.close();
        inventory.release(session.getSpotId());
        return session;
    }

    private static String normalize(String plate) {
        return plate.trim().toUpperCase(Locale.ROOT);
    }
}