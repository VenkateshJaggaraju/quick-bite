package com.quickchaat.userservice.config;

import com.quickchaat.userservice.constants.Role;
import com.quickchaat.userservice.model.Users;
import com.quickchaat.userservice.repo.UserRepository;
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
                                @Value("${quickchaat.admin.email}") String email,
                                @Value("${quickchaat.admin.password}") String pw) {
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
