package com.quickchaat.menu.mapper;

import com.quickchaat.menu.model.Category;
import com.quickchaat.menu.model.MenuItem;
import com.quickchaat.menu.dto.Dtos.*;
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
