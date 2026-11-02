package com.safepath.kolkata.common.spatial;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Point;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeometryUtilTest {

    @Test
    @DisplayName("Should create valid JTS Point with SRID 4326")
    void testCreatePointValid() {
        double lat = 22.5726;
        double lon = 88.3639;

        Point point = GeometryUtil.createPoint(lat, lon);

        assertThat(point).isNotNull();
        assertThat(point.getSRID()).isEqualTo(4326);
        assertThat(GeometryUtil.getLatitude(point)).isEqualTo(lat);
        assertThat(GeometryUtil.getLongitude(point)).isEqualTo(lon);
    }

    @Test
    @DisplayName("Should reject invalid latitude")
    void testInvalidLatitude() {
        assertThatThrownBy(() -> GeometryUtil.createPoint(95.0, 88.3639))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Latitude must be between -90 and 90");
    }

    @Test
    @DisplayName("Should reject invalid longitude")
    void testInvalidLongitude() {
        assertThatThrownBy(() -> GeometryUtil.createPoint(22.5726, 185.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Longitude must be between -180 and 180");
    }

    @Test
    @DisplayName("Should accurately compute Haversine distance between Kolkata landmarks")
    void testHaversineDistance() {
        // Park Street (22.5512, 88.3562) to SSKM Hospital (22.5398, 88.3426)
        double distance = GeometryUtil.haversineDistanceMeters(22.5512, 88.3562, 22.5398, 88.3426);

        // Geodesic distance is approx ~1.9 km to 2.0 km
        assertThat(distance).isBetween(1800.0, 2200.0);
    }
}
