package com.cityroute.place.catalog;

import java.util.List;

/**
 * External POI source. Tests and the default demo never call this; seed data
 * is the catalog of record. Flip {@code cityroute.osm.enabled} to import.
 */
public interface PoiCatalog {

    List<ImportedPoi> fetchDublinPois();

    record ImportedPoi(
            String osmId,
            String name,
            String categoryHint,
            double lat,
            double lng,
            String description
    ) {
    }
}
