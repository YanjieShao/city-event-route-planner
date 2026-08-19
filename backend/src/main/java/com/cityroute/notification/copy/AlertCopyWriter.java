package com.cityroute.notification.copy;

import com.cityroute.notification.impact.DisruptionImpact;

import java.time.Instant;
import java.time.ZoneId;

public interface AlertCopyWriter {

    AlertCopy write(String itineraryTitle, Instant dayStart, String destination, DisruptionImpact impact);

    default AlertCopy write(String itineraryTitle,
                            Instant dayStart,
                            String destination,
                            DisruptionImpact impact,
                            ZoneId zone) {
        return write(itineraryTitle, dayStart, destination, impact);
    }
}
