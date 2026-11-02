package com.safepath.kolkata.location;

import com.safepath.kolkata.location.dto.LocationSearchResult;
import com.safepath.kolkata.location.dto.ReverseGeocodeResult;
import com.safepath.kolkata.location.provider.GeocodingProvider;
import com.safepath.kolkata.location.service.LocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationServiceTest {

    @Mock
    private GeocodingProvider geocodingProvider;

    private LocationService locationService;

    @BeforeEach
    void setUp() {
        locationService = new LocationService(geocodingProvider);
    }

    @Test
    @DisplayName("Should forward place search to geocoding provider")
    void testSearchPlaces() {
        when(geocodingProvider.search("Park Street")).thenReturn(List.of(
                LocationSearchResult.builder()
                        .displayName("Park Street, Kolkata")
                        .latitude(22.5512)
                        .longitude(88.3562)
                        .build()
        ));

        List<LocationSearchResult> results = locationService.search("Park Street");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getDisplayName()).isEqualTo("Park Street, Kolkata");
    }

    @Test
    @DisplayName("Should reject invalid coordinates in reverse geocode")
    void testReverseGeocodeValidation() {
        assertThatThrownBy(() -> locationService.reverseGeocode(105.0, 88.3562))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should reverse geocode coordinates properly")
    void testReverseGeocodeSuccess() {
        when(geocodingProvider.reverseGeocode(22.5398, 88.3426)).thenReturn(
                ReverseGeocodeResult.builder()
                        .displayName("SSKM Hospital, Kolkata")
                        .city("Kolkata")
                        .latitude(22.5398)
                        .longitude(88.3426)
                        .build()
        );

        ReverseGeocodeResult result = locationService.reverseGeocode(22.5398, 88.3426);

        assertThat(result).isNotNull();
        assertThat(result.getCity()).isEqualTo("Kolkata");
        verify(geocodingProvider).reverseGeocode(22.5398, 88.3426);
    }
}
