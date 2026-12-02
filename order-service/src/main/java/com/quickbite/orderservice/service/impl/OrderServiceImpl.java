package com.quickbite.orderservice.service.impl;

import com.quickbite.common.common.ApiException;
import com.quickbite.common.common.Events;
import com.quickbite.orderservice.dto.Dtos.*;
import com.quickbite.orderservice.service.CartService;
import com.quickbite.orderservice.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private CartService cartService;

    @Value("${quickbite.order.skip-remote-validation:false}") private boolean skipValidation;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long customerId, PlaceOrderRequest request) {
        CartResponse cart = cartService.get(customerId);

        if(cart.items().isEmpty()){
            throw ApiException.badRequest("Cart is Empty");
        }

        List<Events.Item> events = new ArrayList<>();

        if(skipValidation) {
                cart
                    .items()
                    .forEach(item ->
                            events.add(new Events.Item(item.menuItemId(),
                                                        item.name(),
                                                        item.unitPrice(),
                                                        item.quantity()
                                    )
                            )
                    );
        } else {

        }

        return null;
    }
}
