package com.safepath.kolkata.location;

import com.safepath.kolkata.location.dto.LocationSearchResult;
import com.safepath.kolkata.location.dto.ReverseGeocodeResult;
import com.safepath.kolkata.location.provider.NominatimGeocodingProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NominatimGeocodingProviderTest {

    private NominatimGeocodingProvider provider;

    @BeforeEach
    void setUp() {
        // Point to invalid local port to simulate external provider failure and verify graceful fallback
        provider = new NominatimGeocodingProvider(
                WebClient.builder(),
                "http://127.0.0.1:19999",
                "SafePathKolkata/Test"
        );
    }

    @Test
    @DisplayName("Should gracefully fallback to curated Kolkata data when Nominatim is unreachable")
    void testSearchFallback() {
        List<LocationSearchResult> results = provider.search("Park Street");

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getDisplayName()).contains("Park Street");
        assertThat(results.get(0).getLatitude()).isEqualTo(22.5512);
        assertThat(results.get(0).getLongitude()).isEqualTo(88.3562);
    }

    @Test
    @DisplayName("Should gracefully fallback reverse geocode when external provider is unreachable")
    void testReverseGeocodeFallback() {
        ReverseGeocodeResult result = provider.reverseGeocode(22.5726, 88.3639);

        assertThat(result).isNotNull();
        assertThat(result.getCity()).isEqualTo("Kolkata");
        assertThat(result.getDisplayName()).contains("Kolkata");
    }
}
