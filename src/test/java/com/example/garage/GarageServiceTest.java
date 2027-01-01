package com.example.garage;

import static org.junit.jupiter.api.Assertions.*;

import com.example.garage.inventory.InventoryService;
import com.example.garage.inventory.SpotStatus;
import com.example.garage.session.SessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@Transactional
class GarageServiceTest {
    @Autowired InventoryService inventory;
    @Autowired SessionService sessions;

    @Test
    void checkInThenOutFreesTheSpot() {
        int free = inventory.list(SpotStatus.AVAILABLE).size();
        sessions.checkIn("test-1", null);
        assertEquals(free - 1, inventory.list(SpotStatus.AVAILABLE).size());
        assertNotNull(sessions.checkOut("TEST-1").getCheckOutAt());
        assertEquals(free, inventory.list(SpotStatus.AVAILABLE).size());
    }

    @Test
    void sameCarCannotCheckInTwice() {
        sessions.checkIn("TEST-2", null);
        assertThrows(ResponseStatusException.class, () -> sessions.checkIn("test-2", null));
    }

    @Test
    void occupiedSpotCannotBeReused() {
        Long spot = sessions.checkIn("TEST-3", null).getSpotId();
        assertThrows(ResponseStatusException.class, () -> sessions.checkIn("TEST-4", spot));
    }
}