package com.safepath.kolkata.route.entity;

import com.safepath.kolkata.route.dto.RoutePreference;
import com.safepath.kolkata.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "route_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "source_location", nullable = false, columnDefinition = "geometry(Point, 4326)")
    private Point sourceLocation;

    @Column(name = "destination_location", nullable = false, columnDefinition = "geometry(Point, 4326)")
    private Point destinationLocation;

    @Column(name = "source_address")
    private String sourceAddress;

    @Column(name = "destination_address")
    private String destinationAddress;

    @Column(name = "distance_meters", nullable = false)
    private double distanceMeters;

    @Column(name = "duration_seconds", nullable = false)
    private long durationSeconds;

    @Enumerated(EnumType.STRING)
    @Column(name = "selected_route_type", nullable = false, length = 50)
    @Builder.Default
    private RoutePreference selectedRouteType = RoutePreference.FASTEST;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
