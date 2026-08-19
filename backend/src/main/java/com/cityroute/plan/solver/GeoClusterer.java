package com.cityroute.plan.solver;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Splits stops into geographic day-buckets. Cuts sit on the largest gaps
 * along the axis with more spread, so a north-shore wharf is not paired
 * with a south-bank courtyard just because they share a longitude.
 */
public final class GeoClusterer {

    private GeoClusterer() {
    }

    public static List<List<StopCandidate>> partition(List<StopCandidate> points, int k) {
        int buckets = Math.max(1, k);
        List<List<StopCandidate>> out = new ArrayList<>();
        if (points.isEmpty()) {
            for (int i = 0; i < buckets; i++) {
                out.add(new ArrayList<>());
            }
            return out;
        }
        if (buckets == 1 || points.size() == 1) {
            out.add(new ArrayList<>(points));
            for (int i = 1; i < buckets; i++) {
                out.add(new ArrayList<>());
            }
            return out;
        }
        List<StopCandidate> sorted = sortAlongSpread(points);
        int n = sorted.size();
        if (buckets >= n) {
            for (StopCandidate point : sorted) {
                List<StopCandidate> bucket = new ArrayList<>();
                bucket.add(point);
                out.add(bucket);
            }
            while (out.size() < buckets) {
                out.add(new ArrayList<>());
            }
            return out;
        }
        int[] cuts = largestGapCuts(sorted, buckets - 1);
        int cursor = 0;
        for (int cut : cuts) {
            out.add(new ArrayList<>(sorted.subList(cursor, cut + 1)));
            cursor = cut + 1;
        }
        out.add(new ArrayList<>(sorted.subList(cursor, n)));
        return out;
    }

    public static GeoPoint centroid(List<StopCandidate> points, GeoPoint fallback) {
        if (points == null || points.isEmpty()) {
            return fallback;
        }
        double lat = 0;
        double lng = 0;
        for (StopCandidate stop : points) {
            lat += stop.point().lat();
            lng += stop.point().lng();
        }
        return new GeoPoint(lat / points.size(), lng / points.size());
    }

    private static List<StopCandidate> sortAlongSpread(List<StopCandidate> points) {
        double minLat = points.stream().mapToDouble(stop -> stop.point().lat()).min().orElse(0);
        double maxLat = points.stream().mapToDouble(stop -> stop.point().lat()).max().orElse(0);
        double minLng = points.stream().mapToDouble(stop -> stop.point().lng()).min().orElse(0);
        double maxLng = points.stream().mapToDouble(stop -> stop.point().lng()).max().orElse(0);
        double meanLat = (minLat + maxLat) / 2;
        double meanLng = (minLng + maxLng) / 2;
        double latKm = WalkingHaversineEstimator.haversineKm(
                new GeoPoint(minLat, meanLng), new GeoPoint(maxLat, meanLng));
        double lngKm = WalkingHaversineEstimator.haversineKm(
                new GeoPoint(meanLat, minLng), new GeoPoint(meanLat, maxLng));
        List<StopCandidate> sorted = new ArrayList<>(points);
        if (latKm >= lngKm) {
            sorted.sort(Comparator.comparingDouble((StopCandidate stop) -> stop.point().lat())
                    .thenComparingDouble(stop -> stop.point().lng()));
        } else {
            sorted.sort(Comparator.comparingDouble((StopCandidate stop) -> stop.point().lng())
                    .thenComparingDouble(stop -> stop.point().lat()));
        }
        return sorted;
    }

    private static int[] largestGapCuts(List<StopCandidate> sorted, int cutCount) {
        int gaps = sorted.size() - 1;
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < gaps; i++) {
            order.add(i);
        }
        order.sort(Comparator
                .comparingDouble((Integer i) -> -WalkingHaversineEstimator.haversineKm(
                        sorted.get(i).point(), sorted.get(i + 1).point()))
                .thenComparingInt(i -> {
                    int left = i + 1;
                    int right = sorted.size() - i - 1;
                    return Math.abs(left - right);
                }));
        return IntStream.range(0, cutCount)
                .map(order::get)
                .sorted()
                .toArray();
    }
}
