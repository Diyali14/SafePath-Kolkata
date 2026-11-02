package com.safepath.kolkata.savedplace;

import com.safepath.kolkata.common.dto.CoordinatesDto;
import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.savedplace.dto.PlaceType;
import com.safepath.kolkata.savedplace.dto.SavedPlaceRequest;
import com.safepath.kolkata.savedplace.dto.SavedPlaceResponse;
import com.safepath.kolkata.savedplace.entity.SavedPlace;
import com.safepath.kolkata.savedplace.repository.SavedPlaceRepository;
import com.safepath.kolkata.savedplace.service.SavedPlaceService;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SavedPlaceServiceTest {

    @Mock
    private SavedPlaceRepository savedPlaceRepository;

    @Mock
    private UserRepository userRepository;

    private SavedPlaceService savedPlaceService;

    @BeforeEach
    void setUp() {
        savedPlaceService = new SavedPlaceService(savedPlaceRepository, userRepository);
    }

    @Test
    @DisplayName("Should save a new personal place for user")
    void testCreateSavedPlace() {
        UUID userId = UUID.randomUUID();
        User user = User.builder().id(userId).build();

        SavedPlaceRequest request = SavedPlaceRequest.builder()
                .name("College Campus")
                .address("College Street, Kolkata")
                .location(CoordinatesDto.builder().latitude(22.5728).longitude(88.3622).build())
                .placeType(PlaceType.COLLEGE)
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        UUID placeId = UUID.randomUUID();
        when(savedPlaceRepository.save(any(SavedPlace.class))).thenAnswer(invocation -> {
            SavedPlace p = invocation.getArgument(0);
            p.setId(placeId);
            p.setCreatedAt(Instant.now());
            return p;
        });

        SavedPlaceResponse response = savedPlaceService.createSavedPlace(userId, request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(placeId);
        assertThat(response.getName()).isEqualTo("College Campus");
        assertThat(response.getPlaceType()).isEqualTo(PlaceType.COLLEGE);
    }

    @Test
    @DisplayName("Should return paginated saved places strictly filtered by user ownership")
    void testGetSavedPlaces() {
        UUID userId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        SavedPlace place = SavedPlace.builder()
                .id(UUID.randomUUID())
                .name("Home")
                .location(GeometryUtil.createPoint(22.5800, 88.4200))
                .placeType(PlaceType.HOME)
                .createdAt(Instant.now())
                .build();

        when(savedPlaceRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable))
                .thenReturn(new PageImpl<>(List.of(place), pageable, 1));

        PagedResponse<SavedPlaceResponse> response = savedPlaceService.getSavedPlaces(userId, pageable);

        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getName()).isEqualTo("Home");
    }
}
