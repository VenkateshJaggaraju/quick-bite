package com.quickchaat.orderservice.service.impl;

import com.quickchaat.common.common.ApiException;
import com.quickchaat.orderservice.dto.Dtos.*;
import com.quickchaat.orderservice.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

//  RedisTemplate used to communicate with Redis.
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper json;

    //convert Long into a unique string identifier(e.g., key -> cart:101)
    private String key(Long customerId){
        return "cart:"+customerId;
    }

    private HashOperations<String, String, String> ops(){
        /*
        HashOperations<H, HK, HV> is a Spring Data Redis interface
        for running Redis hash (map-like) commands through a RedisTemplate.
        H: Type of the outer Redis key (hash name).
        HK: Type of the hash-field key inside the map.
        HV: Type of the hash-field value.
         */
        return redisTemplate.opsForHash();
    }

//  Convert Redis-JSON-String into a CartItem Java object.
    private CartItem read(String data){
        try {
            return json.readValue(data, CartItem.class);
        }catch (Exception exception){
            throw new IllegalStateException(exception);
        }
    }

//  Convert a CartItem Java object into a Redis-JSON-String.
    private String write(CartItem item){
        try {
            return json.writeValueAsString(item);
        }catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }


//  retrieving the shopping cart belonging to the currently logged-in customer
    @Override
    public CartResponse get(Long customerId) {

        List<CartItem> items = ops()
                                .values(key(customerId))
                                .stream()
                                .map(this::read)
                                .sorted(Comparator.comparing(CartItem::menuItemId)) //It sorts all CartItem objects based on their menuItemId in ascending order.
                                .toList();

//      CartItem::menuItemId equivalent to item -> item.menuItemId()

        BigDecimal subtotal = items
                                .stream()
                                .map(item -> item.unitPrice()
                                                        .multiply(BigDecimal.valueOf(item.quantity()))
                                )
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(items.isEmpty() ? null : items.get(0).restaurantId(),
                                items,
                                subtotal
        );
    }

    @Override
    public CartResponse add(Long customerId, AddCartItemRequest request) {
        String cartKey = key(customerId);
        String itemKey = request.menuItemId().toString();
        List<CartItem> currentItems = ops().values(cartKey).stream().map(this::read).toList();

        if (!currentItems.isEmpty() && currentItems.stream()
                .anyMatch(item -> !item.restaurantId().equals(request.restaurantId()))) {
            throw ApiException.conflict("A cart can contain items from only one restaurant");
        }

        CartItem existing = currentItems.stream()
                .filter(item -> item.menuItemId().equals(request.menuItemId()))
                .findFirst()
                .orElse(null);
        int quantity = request.quantity() + (existing == null ? 0 : existing.quantity());
        if (quantity > 50) throw ApiException.badRequest("Cart item quantity cannot exceed 50");

        CartItem item = new CartItem(request.restaurantId(), request.menuItemId(), request.name(),
                request.unitPrice(), quantity);
        ops().put(cartKey, itemKey, write(item));
        return get(customerId);
    }

    @Override
    public CartResponse setQuantity(Long customerId, Long menuItemId, int quantity) {
        String cartKey = key(customerId);
        String itemKey = menuItemId.toString();
        String data = ops().get(cartKey, itemKey);
        if (data == null) throw ApiException.notFound("Cart item not found");

        CartItem existing = read(data);
        CartItem updated = new CartItem(existing.restaurantId(), existing.menuItemId(),
                existing.name(), existing.unitPrice(), quantity);
        ops().put(cartKey, itemKey, write(updated));
        return get(customerId);
    }

    @Override
    public CartResponse remove(Long customerId, Long menuItemId) {
        ops().delete(key(customerId), menuItemId.toString());
        return get(customerId);
    }

    @Override
    public void clear(Long customerId) {
        redisTemplate.delete(key(customerId));
    }
}
