package com.quickchaat.notification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", fallback = UserClient.Fallback.class)
public interface UserClient {
    record UserInfo(Long id, String email, String fullName, String phone) {
    }

    @GetMapping("/internal/users/{id}")
    UserInfo get(@PathVariable Long id);

    /**
     * Contact details are best-effort: when user-service is down we still store the in-app notification.
     */
    @Component
    class Fallback implements UserClient {
        public UserInfo get(Long id) {
            return null;
        }
    }
}
