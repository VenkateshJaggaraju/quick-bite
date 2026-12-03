package com.quickbite.userservice.constants;

import com.quickbite.userservice.model.Users;
import com.quickbite.userservice.repo.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AppConfig {

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner seedAdmin(UserRepository userRepository,
                                PasswordEncoder encoder,
                                @Value("${quickbite.admin.email}") String email,
                                @Value("${quickbite.admin.password}") String password){
        return args -> {
            if (!userRepository.existsByEmailIgnoreCase(email)) {

                Users user = new Users();
                user.setEmail(email);
                user.setPasswordHash(encoder.encode(password));
                user.setFullName("Platform Admin");
                user.setRole(Role.ADMIN);
                userRepository.save(user);
            }
        };
    }
}
