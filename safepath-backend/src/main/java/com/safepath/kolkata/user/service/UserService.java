package com.safepath.kolkata.user.service;

import com.safepath.kolkata.common.exception.DuplicateResourceException;
import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.user.dto.UpdateUserRequest;
import com.safepath.kolkata.user.dto.UserPreferenceDto;
import com.safepath.kolkata.user.dto.UserProfileResponse;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.entity.UserPreference;
import com.safepath.kolkata.user.repository.UserPreferenceRepository;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserPreferenceRepository userPreferenceRepository;

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile(UUID userId) {
        User user = getUserOrThrow(userId);
        return UserProfileResponse.from(user);
    }

    @Transactional
    public UserProfileResponse updateCurrentUserProfile(UUID userId, UpdateUserRequest request) {
        User user = getUserOrThrow(userId);

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }

        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            String newPhone = request.getPhone().trim();
            if (!newPhone.equals(user.getPhone()) && userRepository.existsByPhone(newPhone)) {
                throw new DuplicateResourceException("Phone number is already associated with another account");
            }
            user.setPhone(newPhone);
        }

        User updatedUser = userRepository.save(user);
        return UserProfileResponse.from(updatedUser);
    }

    @Transactional
    public void deleteCurrentUser(UUID userId) {
        User user = getUserOrThrow(userId);
        userRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public List<UserPreferenceDto> getPreferences(UUID userId) {
        return userPreferenceRepository.findByUserId(userId).stream()
                .map(p -> new UserPreferenceDto(p.getPreferenceKey(), p.getPreferenceValue()))
                .toList();
    }

    @Transactional
    public UserPreferenceDto setPreference(UUID userId, UserPreferenceDto dto) {
        User user = getUserOrThrow(userId);

        UserPreference preference = userPreferenceRepository.findByUserIdAndPreferenceKey(userId, dto.getKey())
                .orElseGet(() -> UserPreference.builder()
                        .user(user)
                        .preferenceKey(dto.getKey())
                        .build());

        preference.setPreferenceValue(dto.getValue());
        userPreferenceRepository.save(preference);
        return dto;
    }

    private User getUserOrThrow(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }
}
