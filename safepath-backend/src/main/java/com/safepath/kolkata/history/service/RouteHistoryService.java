package com.safepath.kolkata.history.service;

import com.safepath.kolkata.common.dto.PagedResponse;
import com.safepath.kolkata.common.exception.ResourceNotFoundException;
import com.safepath.kolkata.history.dto.RouteHistoryResponse;
import com.safepath.kolkata.route.entity.RouteHistory;
import com.safepath.kolkata.route.repository.RouteHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RouteHistoryService {

    private final RouteHistoryRepository routeHistoryRepository;

    @Transactional(readOnly = true)
    public PagedResponse<RouteHistoryResponse> getRouteHistory(UUID userId, Pageable pageable) {
        Page<RouteHistory> page = routeHistoryRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PagedResponse.from(page.map(RouteHistoryResponse::from));
    }

    @Transactional(readOnly = true)
    public RouteHistoryResponse getRouteHistoryById(UUID userId, UUID historyId) {
        RouteHistory history = routeHistoryRepository.findByIdAndUserId(historyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("RouteHistory", "id", historyId));
        return RouteHistoryResponse.from(history);
    }

    @Transactional
    public void deleteRouteHistory(UUID userId, UUID historyId) {
        RouteHistory history = routeHistoryRepository.findByIdAndUserId(historyId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("RouteHistory", "id", historyId));
        routeHistoryRepository.delete(history);
    }
}
