package com.safepath.kolkata.emergency;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.emergency.dto.*;
import com.safepath.kolkata.emergency.entity.EmergencyContact;
import com.safepath.kolkata.emergency.entity.SosEvent;
import com.safepath.kolkata.emergency.provider.NotificationProvider;
import com.safepath.kolkata.emergency.repository.EmergencyContactRepository;
import com.safepath.kolkata.emergency.repository.SosEventRepository;
import com.safepath.kolkata.emergency.service.SosService;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SosServiceTest {

    @Mock
    private SosEventRepository sosEventRepository;

    @Mock
    private EmergencyContactRepository contactRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationProvider notificationProvider;

    private SosService sosService;

    @BeforeEach
    void setUp() {
        sosService = new SosService(sosEventRepository, contactRepository, userRepository, notificationProvider);
    }

    @Test
    @DisplayName("Should trigger SOS event, notify contacts, and return accurate NOT_CONFIGURED dispatch state")
    void testTriggerSosSuccess() {
        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).build();

        CoordinatesDto location = CoordinatesDto.builder().latitude(22.5726).longitude(88.3639).build();
        SosTriggerRequest request = SosTriggerRequest.builder()
                .location(location)
                .notes("Distress test")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        EmergencyContact contact = EmergencyContact.builder()
                .id(UUID.randomUUID())
                .contactName("Emergency Contact 1")
                .phoneNumber("+919830111222")
                .build();
        when(contactRepository.findByUserIdOrderByIsPrimaryDescCreatedAtAsc(userId)).thenReturn(List.of(contact));

        when(notificationProvider.sendEmergencyAlert(eq(contact), any()))
                .thenReturn(new NotificationProvider.DispatchResult(DeliveryStatus.NOT_CONFIGURED, null));

        UUID sosId = UUID.randomUUID();
        when(sosEventRepository.save(any(SosEvent.class))).thenAnswer(invocation -> {
            SosEvent e = invocation.getArgument(0);
            e.setId(sosId);
            return e;
        });

        SosResponse response = sosService.triggerSos(userId, request);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(SosStatus.TRIGGERED);
        assertThat(response.getNotifications()).hasSize(1);
        assertThat(response.getNotifications().get(0).getDeliveryStatus()).isEqualTo(DeliveryStatus.NOT_CONFIGURED);
    }

    @Test
    @DisplayName("Should cancel an active SOS event")
    void testCancelSos() {
        UUID userId = UUID.randomUUID();
        UUID sosId = UUID.randomUUID();

        SosEvent activeEvent = SosEvent.builder()
                .id(sosId)
                .location(GeometryUtil.createPoint(22.5726, 88.3639))
                .status(SosStatus.TRIGGERED)
                .triggeredAt(Instant.now())
                .notifications(new ArrayList<>())
                .build();

        when(sosEventRepository.findByIdAndUserId(sosId, userId)).thenReturn(Optional.of(activeEvent));
        when(sosEventRepository.save(any(SosEvent.class))).thenAnswer(i -> i.getArgument(0));

        SosResponse response = sosService.cancelSos(userId, sosId);

        assertThat(response.getStatus()).isEqualTo(SosStatus.CANCELLED);
        assertThat(response.getCancelledAt()).isNotNull();
    }
}
