package com.safepath.kolkata.route.provider;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.route.dto.RouteResponse;

import java.util.List;

public interface RouteProvider {

    List<RouteResponse> calculateRoutes(CoordinatesDto source, CoordinatesDto destination, RoutePreference preference);
}
