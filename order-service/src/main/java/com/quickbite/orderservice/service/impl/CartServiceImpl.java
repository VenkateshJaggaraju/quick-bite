package com.quickbite.orderservice.service.impl;

import com.quickbite.orderservice.dto.Dtos.*;
import com.quickbite.orderservice.service.CartService;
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
}
