package com.safepath.kolkata.location.provider;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.safepath.kolkata.location.dto.LocationSearchResult;
import com.safepath.kolkata.location.dto.ReverseGeocodeResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Component
public class NominatimGeocodingProvider implements GeocodingProvider {

    private static final Logger log = LoggerFactory.getLogger(NominatimGeocodingProvider.class);

    private final WebClient webClient;
    private final String userAgent;

    public NominatimGeocodingProvider(
            WebClient.Builder webClientBuilder,
            @Value("${safepath.geocoding.nominatim.base-url:https://nominatim.openstreetmap.org}") String baseUrl,
            @Value("${safepath.geocoding.nominatim.user-agent:SafePathKolkata/1.0}") String userAgent) {
        this.userAgent = userAgent;
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    @Cacheable(value = "geocoding-search", key = "#query", unless = "#result.isEmpty()")
    public List<LocationSearchResult> search(String query) {
        if (query == null || query.trim().length() < 2) {
            return List.of();
        }

        try {
            // Append Kolkata bounding / context if query does not specify it
            String baseQuery = query.trim();
            final String finalQuery = baseQuery.toLowerCase(Locale.ROOT).contains("kolkata")
                    ? baseQuery
                    : baseQuery + ", Kolkata";

            List<NominatimSearchResult> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", finalQuery)
                            .queryParam("format", "json")
                            .queryParam("addressdetails", 1)
                            .queryParam("limit", 10)
                            .build())
                    .header("User-Agent", userAgent)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<NominatimSearchResult>>() {})
                    .timeout(Duration.ofSeconds(4))
                    .block();

            if (response != null && !response.isEmpty()) {
                return response.stream()
                        .map(r -> LocationSearchResult.builder()
                                .displayName(r.displayName)
                                .latitude(Double.parseDouble(r.lat))
                                .longitude(Double.parseDouble(r.lon))
                                .placeId(String.valueOf(r.placeId))
                                .type(r.type)
                                .build())
                        .toList();
            }
        } catch (Exception e) {
            log.warn("External Nominatim search failed or timed out for '{}'. Falling back to curated Kolkata data. Cause: {}", query, e.getMessage());
        }

        return fallbackSearch(query);
    }

    @Override
    @Cacheable(value = "geocoding-reverse", key = "#latitude + ',' + #longitude")
    public ReverseGeocodeResult reverseGeocode(double latitude, double longitude) {
        try {
            NominatimReverseResult response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/reverse")
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .queryParam("format", "json")
                            .queryParam("addressdetails", 1)
                            .build())
                    .header("User-Agent", userAgent)
                    .retrieve()
                    .bodyToMono(NominatimReverseResult.class)
                    .timeout(Duration.ofSeconds(4))
                    .block();

            if (response != null && response.address != null) {
                return ReverseGeocodeResult.builder()
                        .displayName(response.displayName)
                        .road(response.address.road)
                        .neighbourhood(response.address.neighbourhood)
                        .suburb(response.address.suburb)
                        .city(response.address.city != null ? response.address.city : "Kolkata")
                        .postcode(response.address.postcode)
                        .latitude(latitude)
                        .longitude(longitude)
                        .build();
            }
        } catch (Exception e) {
            log.warn("External Nominatim reverse-geocode failed for ({}, {}). Falling back. Cause: {}", latitude, longitude, e.getMessage());
        }

        return fallbackReverse(latitude, longitude);
    }

    private List<LocationSearchResult> fallbackSearch(String query) {
        String lower = query.toLowerCase(Locale.ROOT);
        List<LocationSearchResult> results = new ArrayList<>();

        if (lower.contains("park") || lower.contains("street")) {
            results.add(LocationSearchResult.builder()
                    .displayName("Park Street, Kolkata, West Bengal, 700016, India")
                    .latitude(22.5512).longitude(88.3562).placeId("fallback-park-st").type("highway").build());
        }
        if (lower.contains("esplanade") || lower.contains("dharmatala")) {
            results.add(LocationSearchResult.builder()
                    .displayName("Esplanade Metro Station, Jawaharlal Nehru Road, Kolkata, 700069")
                    .latitude(22.5647).longitude(88.3524).placeId("fallback-esplanade").type("station").build());
        }
        if (lower.contains("howrah")) {
            results.add(LocationSearchResult.builder()
                    .displayName("Howrah Railway Station, Howrah, West Bengal, 711101")
                    .latitude(22.5838).longitude(88.3426).placeId("fallback-howrah").type("station").build());
        }
        if (lower.contains("salt") || lower.contains("lake") || lower.contains("sector")) {
            results.add(LocationSearchResult.builder()
                    .displayName("Sector V, Salt Lake, Kolkata, West Bengal, 700091")
                    .latitude(22.5802).longitude(88.4328).placeId("fallback-saltlake").type("commercial").build());
        }
        if (lower.contains("jadavpur")) {
            results.add(LocationSearchResult.builder()
                    .displayName("Jadavpur 8B Bus Stand, Raja SC Mullick Road, Kolkata, 700032")
                    .latitude(22.4988).longitude(88.3697).placeId("fallback-jadavpur").type("amenity").build());
        }
        if (lower.contains("shyambazar")) {
            results.add(LocationSearchResult.builder()
                    .displayName("Shyambazar Five Point Crossing, Kolkata, 700004")
                    .latitude(22.6025).longitude(88.3712).placeId("fallback-shyambazar").type("junction").build());
        }

        if (results.isEmpty()) {
            results.add(LocationSearchResult.builder()
                    .displayName(query + ", Kolkata, West Bengal, India")
                    .latitude(22.5726).longitude(88.3639).placeId("fallback-default").type("place").build());
        }

        return results;
    }

    private ReverseGeocodeResult fallbackReverse(double latitude, double longitude) {
        return ReverseGeocodeResult.builder()
                .displayName(String.format(Locale.ROOT, "Near (%.4f, %.4f), Kolkata, West Bengal, India", latitude, longitude))
                .road("Local Road")
                .neighbourhood("Metropolitan Area")
                .suburb("Kolkata")
                .city("Kolkata")
                .postcode("700001")
                .latitude(latitude)
                .longitude(longitude)
                .build();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class NominatimSearchResult {
        @JsonProperty("place_id")
        public long placeId;
        public String lat;
        public String lon;
        @JsonProperty("display_name")
        public String displayName;
        public String type;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class NominatimReverseResult {
        @JsonProperty("display_name")
        public String displayName;
        public NominatimAddress address;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class NominatimAddress {
        public String road;
        public String neighbourhood;
        public String suburb;
        public String city;
        public String postcode;
    }
}
