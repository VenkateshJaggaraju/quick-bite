package com.quickbite.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.common.common.AuthUser;
import com.quickbite.common.common.PageResponse;
import com.quickbite.restaurant.model.Restaurant.Approval;
import com.quickbite.restaurant.dto.Dtos.*;
import com.quickbite.restaurant.service.RestaurantService;
import jakarta.validation.Valid;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class RestaurantController {
    @Autowired
    private RestaurantService svc;

    @PostMapping("/api/restaurants")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public RestaurantResponse register(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody RestaurantRequest r) {
        return svc.register(u, r);
    }

    @GetMapping("/api/restaurants")
    public PageResponse<RestaurantResponse> list(@AuthenticationPrincipal AuthUser u, @RequestParam(required = false) Approval approval,
                                                 @RequestParam(required = false) Boolean open, @PageableDefault(size = 20, sort = "name") Pageable p) {
        return svc.search(u, null, null, open, approval, p);
    }

    @GetMapping("/api/restaurants/search")
    public PageResponse<RestaurantResponse> search(@AuthenticationPrincipal AuthUser u, @RequestParam(required = false) String q, @RequestParam(required = false) String cuisine,
                                                   @RequestParam(required = false) Boolean open, @PageableDefault(size = 20, sort = "name") Pageable p) {
        return svc.search(u, q, cuisine, open, null, p);
    }

    @GetMapping("/api/restaurants/nearby")
    public List<RestaurantResponse> nearby(@RequestParam double lat, @RequestParam double lng, @RequestParam(defaultValue = "5") double radiusKm, @RequestParam(defaultValue = "20") int limit) {
        return svc.nearby(lat, lng, Math.min(radiusKm, 50), Math.min(limit, 50));
    }

    @GetMapping("/api/restaurants/owner/me")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public List<RestaurantResponse> mine(@AuthenticationPrincipal AuthUser u) {
        return svc.mine(u.id());
    }

    @GetMapping("/api/restaurants/{id}")
    public RestaurantResponse get(@PathVariable Long id) {
        return svc.get(id);
    }

    @PutMapping("/api/restaurants/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public RestaurantResponse update(@AuthenticationPrincipal AuthUser u, @PathVariable Long id, @Valid @RequestBody RestaurantRequest r) {
        return svc.update(u, id, r);
    }

    @PatchMapping("/api/restaurants/{id}/availability")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public RestaurantResponse availability(@AuthenticationPrincipal AuthUser u, @PathVariable Long id, @RequestBody AvailabilityRequest r) {
        return svc.setOpen(u, id, r.open());
    }

    @PatchMapping("/api/restaurants/{id}/approval")
    @PreAuthorize("hasRole('ADMIN')")
    public RestaurantResponse approval(@PathVariable Long id, @RequestBody ApprovalRequest r) {
        return svc.review(id, r.approved(), r.reason());
    }

    // ---- internal (Feign) ----
    @GetMapping("/internal/restaurants/{id}")
    public RestaurantInfo info(@PathVariable Long id) {
        return svc.info(id);
    }

    @GetMapping("/internal/restaurants/{id}/location")
    public Location location(@PathVariable Long id) {
        return svc.location(id);
    }
}
