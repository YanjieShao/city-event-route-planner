package com.cityroute.notification.copy;

import com.cityroute.notification.impact.DisruptionImpact;

public interface AlertCopyWriter {

    AlertCopy write(String itineraryTitle, String destination, DisruptionImpact impact);
}
