package com.quickchaat.menu.service;

import com.quickchaat.common.common.*;
import com.quickchaat.menu.dto.Dtos.*;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface MenuService {
    public CategoryResponse createCategory(AuthUser user, Long restaurantId, CategoryRequest request);

    public List<CategoryResponse> listCategories(Long restaurantId);

    public MenuItemResponse addItem(AuthUser user, Long restaurantId, MenuItemRequest request);

    public MenuItemResponse update(AuthUser user, Long id, MenuItemRequest request);

    public void delete(AuthUser user, Long id);

    public MenuItemResponse setAvailability(AuthUser user, Long id, boolean available);

    public MenuItemResponse setPrice(AuthUser user, Long id, BigDecimal price);

    public MenuItemResponse get(Long id);

    public List<MenuItemResponse> menu(Long restaurantId);

    public PageResponse<MenuItemResponse> search(String q, Long restaurantId, Boolean available, BigDecimal maxPrice, Pageable pageable);

    public List<ValidatedItem> validate(ValidateRequest request);
}
