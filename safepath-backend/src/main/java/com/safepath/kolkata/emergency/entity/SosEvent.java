package com.safepath.kolkata.emergency.entity;

import com.safepath.kolkata.emergency.dto.SosStatus;
import com.safepath.kolkata.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sos_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SosEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "location", nullable = false, columnDefinition = "geometry(Point, 4326)")
    private Point location;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private SosStatus status = SosStatus.TRIGGERED;

    @CreationTimestamp
    @Column(name = "triggered_at", nullable = false, updatable = false)
    private Instant triggeredAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Builder.Default
    @OneToMany(mappedBy = "sosEvent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SosNotification> notifications = new ArrayList<>();
}
