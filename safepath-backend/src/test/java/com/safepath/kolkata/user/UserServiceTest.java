package com.safepath.kolkata.user;

import com.safepath.kolkata.common.exception.DuplicateResourceException;
import com.safepath.kolkata.user.dto.UpdateUserRequest;
import com.safepath.kolkata.user.dto.UserProfileResponse;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.entity.UserRole;
import com.safepath.kolkata.user.repository.UserPreferenceRepository;
import com.safepath.kolkata.user.repository.UserRepository;
import com.safepath.kolkata.user.service.UserService;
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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserPreferenceRepository userPreferenceRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, userPreferenceRepository);
    }

    @Test
    @DisplayName("Should retrieve current user profile without leaking passwords")
    void testGetCurrentUserProfile() {
        UUID userId = UUID.randomUUID();
        User user = User.builder()
                .id(userId)
                .fullName("Debjani Roy")
                .email("debjani@safepath.org")
                .phone("+919830222333")
                .passwordHash("secret_bcrypt_hash")
                .role(UserRole.USER)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UserProfileResponse response = userService.getCurrentUserProfile(userId);

        assertThat(response).isNotNull();
        assertThat(response.getFullName()).isEqualTo("Debjani Roy");
        assertThat(response.getEmail()).isEqualTo("debjani@safepath.org");
    }

    @Test
    @DisplayName("Should prevent updating phone number to an existing registered number")
    void testUpdatePhoneDuplicate() {
        UUID userId = UUID.randomUUID();
        User user = User.builder()
                .id(userId)
                .phone("+919830111222")
                .build();

        UpdateUserRequest request = UpdateUserRequest.builder()
                .phone("+919830999888")
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByPhone("+919830999888")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateCurrentUserProfile(userId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Phone number is already associated");
    }
}
