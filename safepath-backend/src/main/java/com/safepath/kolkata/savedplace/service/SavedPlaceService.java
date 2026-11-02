package com.safepath.kolkata.savedplace.service;

import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.common.spatial.GeometryUtil;
import com.safepath.kolkata.savedplace.dto.SavedPlaceRequest;
import com.safepath.kolkata.savedplace.dto.SavedPlaceResponse;
import com.safepath.kolkata.savedplace.entity.SavedPlace;
import com.safepath.kolkata.savedplace.repository.SavedPlaceRepository;
import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SavedPlaceService {

    private final SavedPlaceRepository savedPlaceRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public PagedResponse<SavedPlaceResponse> getSavedPlaces(UUID userId, Pageable pageable) {
        Page<SavedPlace> page = savedPlaceRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PagedResponse.from(page.map(SavedPlaceResponse::from));
    }

    @Transactional
    public SavedPlaceResponse createSavedPlace(UUID userId, SavedPlaceRequest request) {
        GeometryUtil.validateCoordinates(request.getLocation().getLatitude(), request.getLocation().getLongitude());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Point point = GeometryUtil.createPoint(
                request.getLocation().getLatitude(),
                request.getLocation().getLongitude()
        );

        SavedPlace place = SavedPlace.builder()
                .user(user)
                .name(request.getName().trim())
                .address(request.getAddress() != null ? request.getAddress().trim() : null)
                .location(point)
                .placeType(request.getPlaceType())
                .build();

        SavedPlace saved = savedPlaceRepository.save(place);
        return SavedPlaceResponse.from(saved);
    }

    @Transactional
    public void deleteSavedPlace(UUID userId, UUID placeId) {
        SavedPlace place = savedPlaceRepository.findByIdAndUserId(placeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("SavedPlace", "id", placeId));
        savedPlaceRepository.delete(place);
    }
}
