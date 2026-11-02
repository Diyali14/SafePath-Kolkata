package com.safepath.kolkata.location.provider;

import com.safepath.kolkata.location.dto.LocationSearchResult;
import com.safepath.kolkata.location.dto.ReverseGeocodeResult;

import java.util.List;

public interface GeocodingProvider {

    List<LocationSearchResult> search(String query);

    ReverseGeocodeResult reverseGeocode(double latitude, double longitude);
}
