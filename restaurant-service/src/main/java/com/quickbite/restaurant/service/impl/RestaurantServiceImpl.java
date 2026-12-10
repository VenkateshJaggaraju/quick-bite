package com.quickbite.restaurant.service.impl;

import com.quickbite.restaurant.service.RestaurantService;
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

@Service @RequiredArgsConstructor @Transactional
public class RestaurantServiceImpl implements RestaurantService {
    private final RestaurantRepository repo;
    @Autowired
    private RestaurantMapper mapper;

    private Restaurant find(Long id) { return repo.findById(id).orElseThrow(() -> ApiException.notFound("Restaurant not found")); }
    private boolean admin(AuthUser u) { return u != null && "ADMIN".equals(u.role()); }
    private void assertOwnerOrAdmin(AuthUser u, Restaurant r) { if (!admin(u) && !r.getOwnerId().equals(u.id())) throw ApiException.forbidden("Not your restaurant"); }

    public RestaurantResponse register(AuthUser u, RestaurantRequest req) {
        Restaurant r = mapper.toEntity(req);
        if (admin(u)) { r.setOwnerId(req.ownerId() != null ? req.ownerId() : u.id()); r.setApprovalStatus(Approval.APPROVED); } // admin-created restaurants skip review
        else r.setOwnerId(u.id());
        return mapper.toResponse(repo.save(r));
    }

    public RestaurantResponse update(AuthUser u, Long id, RestaurantRequest req) {
        Restaurant r = find(id); assertOwnerOrAdmin(u, r);
        mapper.update(req, r);
        return mapper.toResponse(r);
    }

    public RestaurantResponse setOpen(AuthUser u, Long id, boolean open) {
        Restaurant r = find(id);
        if (!r.getOwnerId().equals(u.id())) throw ApiException.forbidden("Not your restaurant");
        if (open && r.getApprovalStatus() != Approval.APPROVED) throw ApiException.conflict("Restaurant is not approved yet");
        r.setOpen(open);
        return mapper.toResponse(r);
    }

    public RestaurantResponse review(Long id, boolean approved, String reason) {
        Restaurant r = find(id);
        r.setApprovalStatus(approved ? Approval.APPROVED : Approval.REJECTED);
        r.setRejectionReason(approved ? null : reason);
        if (!approved) r.setOpen(false);
        return mapper.toResponse(r);
    }

    @Transactional(readOnly = true)
    public RestaurantResponse get(Long id) { return mapper.toResponse(find(id)); }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> mine(Long ownerId) { return repo.findByOwnerIdOrderByIdDesc(ownerId).stream().map(mapper::toResponse).toList(); }

    /** Public callers only ever see approved restaurants; admins can filter by any approval state. */
    @Transactional(readOnly = true)
    public PageResponse<RestaurantResponse> search(AuthUser caller, String q, String cuisine, Boolean open, Approval approval, Pageable p) {
        Approval effective = admin(caller) ? approval : Approval.APPROVED;
        return PageResponse.of(repo.findAll(RestaurantSpecs.search(q, cuisine, open, effective), p).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> nearby(double lat, double lng, double radiusKm, int limit) {
        double dLat = radiusKm / 111.0, dLng = radiusKm / (111.0 * Math.max(Math.cos(Math.toRadians(lat)), 0.01));
        return repo.findAll(RestaurantSpecs.inBox(lat - dLat, lat + dLat, lng - dLng, lng + dLng)).stream()
            .map(r -> mapper.toResponse(r).withDistance(haversineKm(lat, lng, r.getLatitude(), r.getLongitude())))
            .filter(r -> r.distanceKm() <= radiusKm).sorted(Comparator.comparing(RestaurantResponse::distanceKm)).limit(limit).toList();
    }

    @Transactional(readOnly = true)
    public RestaurantInfo info(Long id) { Restaurant r = find(id); return new RestaurantInfo(r.getId(), r.getOwnerId(), r.getName(), r.isOpen(), r.getApprovalStatus() == Approval.APPROVED); }

    @Transactional(readOnly = true)
    public Location location(Long id) { Restaurant r = find(id); return new Location(r.getId(), r.getName(), r.getAddress(), r.getLatitude(), r.getLongitude()); }

    static double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1), dLng = Math.toRadians(lng2 - lng1);
        double a = Math.pow(Math.sin(dLat / 2), 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLng / 2), 2);
        return 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
