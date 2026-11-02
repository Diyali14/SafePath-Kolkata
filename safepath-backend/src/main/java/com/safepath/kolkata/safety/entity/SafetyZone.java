package com.safepath.kolkata.safety.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Geometry;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "safety_zones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SafetyZone {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "zone_type", nullable = false, length = 50)
    private SafetyZoneType zoneType;

    @Column(name = "geometry", nullable = false, columnDefinition = "geometry(Geometry, 4326)")
    private Geometry geometry;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "data_source", nullable = false, length = 100)
    @Builder.Default
    private String dataSource = "KOLKATA_POLICE";

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
