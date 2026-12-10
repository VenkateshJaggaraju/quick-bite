package com.quickbite.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.common.common.*;
import com.quickbite.restaurant.model.Restaurant;
import com.quickbite.restaurant.model.Restaurant.Approval;
import com.quickbite.restaurant.dto.Dtos.*;
import com.quickbite.restaurant.mapper.RestaurantMapper;
import com.quickbite.restaurant.repo.*;

import java.util.Comparator;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface RestaurantService {
    public RestaurantResponse register(AuthUser user, RestaurantRequest request);

    public RestaurantResponse update(AuthUser user, Long id, RestaurantRequest request);

    public RestaurantResponse setOpen(AuthUser user, Long id, boolean open);

    public RestaurantResponse review(Long id, boolean approved, String reason);

    public RestaurantResponse get(Long id);

    public List<RestaurantResponse> mine(Long ownerId);

    public PageResponse<RestaurantResponse> search(AuthUser caller, String q, String cuisine, Boolean open, Approval approval, Pageable pageable);

    public List<RestaurantResponse> nearby(double lat, double lng, double radiusKm, int limit);

    public RestaurantInfo info(Long id);

    public Location location(Long id);
}
