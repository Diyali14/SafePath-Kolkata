package com.safepath.kolkata.emergency;

import com.safepath.kolkata.common.exception.ValidationException;
import com.safepath.kolkata.emergency.dto.EmergencyContactRequest;
import com.safepath.kolkata.emergency.dto.EmergencyContactResponse;
import com.safepath.kolkata.emergency.entity.EmergencyContact;
import com.safepath.kolkata.emergency.repository.EmergencyContactRepository;
import com.safepath.kolkata.emergency.service.EmergencyContactService;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmergencyContactServiceTest {

    @Mock
    private EmergencyContactRepository contactRepository;

    @Mock
    private UserRepository userRepository;

    private EmergencyContactService contactService;

    @BeforeEach
    void setUp() {
        contactService = new EmergencyContactService(contactRepository, userRepository);
    }

    @Test
    @DisplayName("Should successfully add a primary emergency contact")
    void testAddPrimaryContact() {
        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).build();

        EmergencyContactRequest request = EmergencyContactRequest.builder()
                .contactName("Mita Roy")
                .phoneNumber("+919830555444")
                .relationship("Sister")
                .isPrimary(true)
                .build();

        when(contactRepository.countByUserId(userId)).thenReturn(1L);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UUID contactId = UUID.randomUUID();
        when(contactRepository.save(any(EmergencyContact.class))).thenAnswer(invocation -> {
            EmergencyContact c = invocation.getArgument(0);
            c.setId(contactId);
            c.setCreatedAt(Instant.now());
            return c;
        });

        EmergencyContactResponse response = contactService.addContact(userId, request);

        assertThat(response).isNotNull();
        assertThat(response.getContactName()).isEqualTo("Mita Roy");
        assertThat(response.isPrimary()).isTrue();
    }

    @Test
    @DisplayName("Should enforce maximum 5 emergency contacts limit")
    void testEnforceMaxLimit() {
        UUID userId = UUID.randomUUID();
        EmergencyContactRequest request = EmergencyContactRequest.builder()
                .contactName("Sixth Contact")
                .phoneNumber("+919830555444")
                .build();

        when(contactRepository.countByUserId(userId)).thenReturn(5L);

        assertThatThrownBy(() -> contactService.addContact(userId, request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Maximum limit of 5");
    }
}
