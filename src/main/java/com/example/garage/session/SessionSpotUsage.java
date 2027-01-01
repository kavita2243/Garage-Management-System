package com.example.garage.session;

import com.example.garage.inventory.SpotUsage;
import org.springframework.stereotype.Component;

@Component
class SessionSpotUsage implements SpotUsage {
    private final SessionRepository sessions;

    SessionSpotUsage(SessionRepository sessions) { this.sessions = sessions; }

    @Override
    public boolean isInUse(Long spotId) { return sessions.hasActiveSession(spotId); }
}