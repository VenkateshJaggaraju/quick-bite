package com.quickbite.userservice.config;

import com.quickbite.userservice.constants.Role;
import com.quickbite.userservice.model.Users;
import com.quickbite.userservice.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    CommandLineRunner seedAdmin(UserRepository repo, PasswordEncoder enc,
                                @Value("${quickbite.admin.email}") String email,
                                @Value("${quickbite.admin.password}") String pw) {
        return args -> {
            if (!repo.existsByEmailIgnoreCase(email)) {
                Users u = new Users();
                u.setEmail(email);
                u.setPasswordHash(enc.encode(pw));
                u.setFullName("Platform Admin");
                u.setRole(Role.ADMIN);
                repo.save(u);
            }
        };
    }
}
