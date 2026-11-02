package com.safepath.kolkata.emergency.service;

import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.emergency.dto.SosLocationUpdateRequest;
import com.safepath.kolkata.emergency.dto.SosResponse;
import com.safepath.kolkata.emergency.dto.SosStatus;
import com.safepath.kolkata.emergency.dto.SosTriggerRequest;
import com.safepath.kolkata.emergency.entity.EmergencyContact;
import com.safepath.kolkata.emergency.entity.SosEvent;
import com.safepath.kolkata.emergency.entity.SosNotification;
import com.safepath.kolkata.emergency.provider.NotificationProvider;
import com.safepath.kolkata.emergency.repository.EmergencyContactRepository;
import com.safepath.kolkata.emergency.repository.SosEventRepository;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SosService {

    private static final Logger log = LoggerFactory.getLogger(SosService.class);

    private final SosEventRepository sosEventRepository;
    private final EmergencyContactRepository contactRepository;
    private final UserRepository userRepository;
    private final NotificationProvider notificationProvider;

    @Transactional
    public SosResponse triggerSos(UUID userId, SosTriggerRequest request) {
        GeometryUtil.validateCoordinates(request.getLocation().getLatitude(), request.getLocation().getLongitude());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Point point = GeometryUtil.createPoint(
                request.getLocation().getLatitude(),
                request.getLocation().getLongitude()
        );

        SosEvent sosEvent = SosEvent.builder()
                .user(user)
                .location(point)
                .status(SosStatus.TRIGGERED)
                .triggeredAt(Instant.now())
                .notifications(new ArrayList<>())
                .build();

        SosEvent savedEvent = sosEventRepository.save(sosEvent);
        log.warn("🚨 EMERGENCY SOS TRIGGERED BY USER: {} at ({}, {})",
                user.getId(), request.getLocation().getLatitude(), request.getLocation().getLongitude());

        // Dispatch notifications to registered emergency contacts
        List<EmergencyContact> contacts = contactRepository.findByUserIdOrderByIsPrimaryDescCreatedAtAsc(userId);
        for (EmergencyContact contact : contacts) {
            NotificationProvider.DispatchResult result = notificationProvider.sendEmergencyAlert(contact, savedEvent);

            SosNotification notification = SosNotification.builder()
                    .sosEvent(savedEvent)
                    .emergencyContact(contact)
                    .deliveryStatus(result.status())
                    .providerReference(result.reference())
                    .build();

            savedEvent.getNotifications().add(notification);
        }

        SosEvent fullySaved = sosEventRepository.save(savedEvent);
        return SosResponse.from(fullySaved);
    }

    @Transactional(readOnly = true)
    public SosResponse getSosEvent(UUID userId, UUID sosId) {
        SosEvent event = sosEventRepository.findByIdAndUserId(sosId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("SosEvent", "id", sosId));
        return SosResponse.from(event);
    }

    @Transactional
    public SosResponse cancelSos(UUID userId, UUID sosId) {
        SosEvent event = sosEventRepository.findByIdAndUserId(sosId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("SosEvent", "id", sosId));

        event.setStatus(SosStatus.CANCELLED);
        event.setCancelledAt(Instant.now());
        SosEvent updated = sosEventRepository.save(event);

        log.info("SOS Event {} cancelled by user {}", sosId, userId);
        return SosResponse.from(updated);
    }

    @Transactional
    public SosResponse updateLocation(UUID userId, UUID sosId, SosLocationUpdateRequest request) {
        GeometryUtil.validateCoordinates(request.getLocation().getLatitude(), request.getLocation().getLongitude());

        SosEvent event = sosEventRepository.findByIdAndUserId(sosId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("SosEvent", "id", sosId));

        Point point = GeometryUtil.createPoint(
                request.getLocation().getLatitude(),
                request.getLocation().getLongitude()
        );

        event.setLocation(point);
        SosEvent updated = sosEventRepository.save(event);

        log.debug("Live location updated for SOS {}: ({}, {})",
                sosId, request.getLocation().getLatitude(), request.getLocation().getLongitude());
        return SosResponse.from(updated);
    }
}
