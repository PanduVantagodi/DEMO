package com.example.productmanagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import com.example.productmanagement.repository.AdminRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // LOAD ADMIN FROM MYSQL DATABASE

    @Bean
    public UserDetailsService userDetailsService(
            AdminRepository repository) {

        return username -> repository.findByUsername(username)

                .map(admin -> User.withUsername(
                        admin.getUsername())

                        .password(admin.getPassword())

                        .roles(admin.getRole())

                        .build())

                .orElseThrow(() ->
                    new UsernameNotFoundException(
                            "Admin not found"));
    }

    // SECURITY CONFIGURATION

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            .authorizeHttpRequests(auth -> auth

                // PUBLIC PAGES

                .requestMatchers(
                    "/",
                    "/index.html",
                    "/admin-login.html",
                    "/style.css",
                    "/user.js",
                    "/login.js",
                    "/admin.js",
                    "/api/csrf"
                ).permitAll()

                // USER CAN ONLY ADD PRODUCTS

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/products"
                ).permitAll()

                // ADMIN ONLY

                .requestMatchers(
                    "/api/v1/products",
                    "/api/v1/products/**",
                    "/admin.html"
                ).hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            // ADMIN LOGIN

            .formLogin(form -> form

                .loginPage("/admin-login.html")

                .loginProcessingUrl("/login")

                .defaultSuccessUrl("/admin.html", true)

                .failureUrl("/admin-login.html?error=true")

                .permitAll()
            )

            // LOGOUT

            .logout(logout -> logout

                .logoutUrl("/logout")

                .logoutSuccessUrl("/admin-login.html?logout=true")

                .invalidateHttpSession(true)

                .deleteCookies("JSESSIONID")

                .permitAll()
            );

        return http.build();
    }
}