package com.safepath.kolkata.location.service;

import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.location.dto.LocationSearchResult;
import com.safepath.kolkata.location.dto.ReverseGeocodeResult;
import com.safepath.kolkata.location.provider.GeocodingProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final GeocodingProvider geocodingProvider;

    public List<LocationSearchResult> search(String query) {
        if (query == null || query.trim().length() < 2) {
            return List.of();
        }
        return geocodingProvider.search(query.trim());
    }

    public ReverseGeocodeResult reverseGeocode(double latitude, double longitude) {
        GeometryUtil.validateCoordinates(latitude, longitude);
        return geocodingProvider.reverseGeocode(latitude, longitude);
    }
}
