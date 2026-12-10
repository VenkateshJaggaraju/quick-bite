package com.quickbite.menu.mapper;

import com.quickbite.menu.model.Category;
import com.quickbite.menu.model.MenuItem;
import com.quickbite.menu.dto.Dtos.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface MenuMapper {
    CategoryResponse toResponse(Category category);

    @Mapping(target = "category", source = "category.name")
    MenuItemResponse toResponse(MenuItem item);

    @Mapping(target = "menuItemId", source = "id")
    ValidatedItem toValidated(MenuItem item);
}
