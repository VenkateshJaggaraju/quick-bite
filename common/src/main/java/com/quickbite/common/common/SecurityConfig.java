package com.quickbite.common.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

//CAUTION
//File removed
//common/src/main/java/com/quickbite/common/HeaderAuthFilter.java
//This was the old filter that authenticated requests using Gateway-forwarded X-User-Id and X-User-Role headers.

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider)
            throws Exception {

        QuickBiteJwtAuthenticationConvertor converter =
                new QuickBiteJwtAuthenticationConvertor();

        return http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS)
                )

                .authenticationProvider(authenticationProvider)

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(
                                "/api/payments/webhooks/**").permitAll()

                        .requestMatchers(HttpMethod.GET,
                                "/api/restaurants/**",
                                "/api/menu-items/**").permitAll()

                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(converter)
                        )
                )

                .build();
    }

    @Bean
    AuthenticationProvider authenticationProvider(
            QuickBiteUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }
}

//I changed 4 existing files, added 7 new files, and removed the old HeaderAuthFilter.java.

//1. Existing files modified
//File	Location	What changed
//SecurityConfig.java	common/src/main/java/com/quickbite/common/	Replaced old header-based authentication config with OAuth2 Resource Server JWT security
//pom.xml	common/	Added OAuth2 Resource Server dependency
//AuthService.java	user-service/src/main/java/com/quickbite/user/service/	Login now uses AuthenticationManager instead of manually authenticating
//JwtAuthFilter.java	api-gateway/src/main/java/com/quickbite/gateway/	Updated Gateway behavior to forward Bearer JWT rather than identity headers

//2. New files added
//File	Location	Purpose
//JwtDecoderConfig.java	common/src/main/java/com/quickbite/common/	JWT signature validation
//QuickBiteJwtAuthenticationConverter.java	common/src/main/java/com/quickbite/common/	Converts JWT claims to QuickBite authentication
//QuickBiteJwtAuthenticationToken.java	common/src/main/java/com/quickbite/common/	Preserves your AuthUser principal
//UserServiceSecurityConfig.java	user-service/src/main/java/com/quickbite/user/config/	Configures AuthenticationManager and AuthenticationProvider
//QuickBiteUserDetails.java	user-service/src/main/java/com/quickbite/user/security/	Spring Security user representation
//QuickBiteUserDetailsService.java	user-service/src/main/java/com/quickbite/user/security/	Loads user from database by email
//SECURITY_OAUTH2_HYBRID_MIGRATION.md	Project root	Migration notes and testing instructions

//3. File removed
//common/src/main/java/com/quickbite/common/HeaderAuthFilter.java


// MULTI-ADMIN CHANGES
//Included changes
//File location	Change
//user-service/.../dto/Dtos.java	Added AdminCreateRequest; fixed existing password validation typo
//user-service/.../service/UserService.java	Added Admin creation logic with BCrypt password encoding
//user-service/.../web/UserController.java	Added protected POST /api/admin/users
//MULTI_ADMIN_CHANGELOG.md	Change summary, endpoint usage, and sample request