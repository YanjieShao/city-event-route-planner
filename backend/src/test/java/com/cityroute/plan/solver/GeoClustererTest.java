package com.cityroute.plan.solver;

import com.cityroute.place.domain.PlaceCategory;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GeoClustererTest {

    @Test
    void emptyInputYieldsEmptyBuckets() {
        List<List<StopCandidate>> buckets = GeoClusterer.partition(List.of(), 3);
        assertThat(buckets).hasSize(3);
        assertThat(buckets).allMatch(List::isEmpty);
    }

    @Test
    void singlePointLeavesLaterDaysEmpty() {
        StopCandidate only = point("a", -6.26);
        List<List<StopCandidate>> buckets = GeoClusterer.partition(List.of(only), 2);
        assertThat(buckets.get(0)).containsExactly(only);
        assertThat(buckets.get(1)).isEmpty();
    }

    @Test
    void splitsWestToEast() {
        StopCandidate west = point("west", -6.30);
        StopCandidate east = point("east", -6.20);
        List<List<StopCandidate>> buckets = GeoClusterer.partition(List.of(east, west), 2);
        assertThat(buckets.get(0)).extracting(StopCandidate::id).containsExactly("west");
        assertThat(buckets.get(1)).extracting(StopCandidate::id).containsExactly("east");
    }

    @Test
    void keepsCloseEastPairTogetherAndSplitsTheWesternOutlier() {
        StopCandidate west = pointAt("west", 53.3419, -6.2867);
        StopCandidate epic = pointAt("epic", 53.3483, -6.2478);
        StopCandidate market = pointAt("market", 53.3445, -6.2377);
        List<List<StopCandidate>> buckets = GeoClusterer.partition(List.of(west, epic, market), 2);
        assertThat(buckets).anySatisfy(bucket -> assertThat(bucket).extracting(StopCandidate::id)
                .containsExactlyInAnyOrder("epic", "market"));
        assertThat(buckets).anySatisfy(bucket -> assertThat(bucket).extracting(StopCandidate::id)
                .containsExactly("west"));
    }

    @Test
    void isolatesANorthernOutlierInsteadOfARoundTrip() {
        StopCandidate southA = pointAt("south-a", 52.3694, 4.8900);
        StopCandidate southB = pointAt("south-b", 52.3676, 4.8900);
        StopCandidate southC = pointAt("south-c", 52.3600, 4.8852);
        StopCandidate north = pointAt("north", 52.4012, 4.8940);
        List<List<StopCandidate>> buckets = GeoClusterer.partition(List.of(southA, southB, southC, north), 2);
        assertThat(buckets).anySatisfy(bucket -> assertThat(bucket).extracting(StopCandidate::id)
                .containsExactly("north"));
        assertThat(buckets).anySatisfy(bucket -> assertThat(bucket).extracting(StopCandidate::id)
                .containsExactlyInAnyOrder("south-a", "south-b", "south-c"));
    }

    @Test
    void centroidOfTwoStopsIsTheMidpoint() {
        StopCandidate west = point("west", -6.30);
        StopCandidate east = point("east", -6.20);
        GeoPoint origin = new GeoPoint(53.34, -6.26);
        GeoPoint mid = GeoClusterer.centroid(List.of(west, east), origin);
        assertThat(mid.lat()).isEqualTo(53.34);
        assertThat(mid.lng()).isEqualTo(-6.25);
        assertThat(GeoClusterer.centroid(List.of(), origin)).isEqualTo(origin);
        assertThat(GeoClusterer.centroid(null, origin)).isEqualTo(origin);
    }

    @Test
    void extraDaysStayEmptyWhenThereAreFewerPointsThanBuckets() {
        StopCandidate west = point("west", -6.30);
        StopCandidate east = point("east", -6.20);
        List<List<StopCandidate>> buckets = GeoClusterer.partition(List.of(west, east), 5);
        assertThat(buckets).hasSize(5);
        assertThat(buckets.get(0)).hasSize(1);
        assertThat(buckets.get(1)).hasSize(1);
        assertThat(buckets.subList(2, 5)).allMatch(List::isEmpty);
        assertThat(GeoClusterer.partition(List.of(west, east), 1)).hasSize(1);
    }

    private static StopCandidate point(String id, double lng) {
        return pointAt(id, 53.34, lng);
    }

    private static StopCandidate pointAt(String id, double lat, double lng) {
        return new StopCandidate(id, id, PlaceCategory.LANDMARK, id, new GeoPoint(lat, lng),
                Duration.ofMinutes(30), 3, List.of());
    }
}
