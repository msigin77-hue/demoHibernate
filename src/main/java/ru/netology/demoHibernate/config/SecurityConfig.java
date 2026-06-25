package ru.netology.demoHibernate.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
        securedEnabled = true,        // Включаем @Secured
        jsr250Enabled = true,         // Включаем @RolesAllowed
        prePostEnabled = true         // Включаем @PreAuthorize и @PostAuthorize
)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/api/persons/by-city").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(withDefaults())
                .httpBasic(withDefaults());

        return http.build();
    }

    @Bean
    public UserDetailsService users() {
        // Пользователь с ролью READ
        UserDetails userRead = User.builder()
                .username("reader")
                .password("{bcrypt}$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG") // password
                .roles("READ")
                .build();

        // Пользователь с ролью WRITE
        UserDetails userWrite = User.builder()
                .username("writer")
                .password("{bcrypt}$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG") // password
                .roles("WRITE")
                .build();

        // Пользователь с ролью DELETE
        UserDetails userDelete = User.builder()
                .username("deleter")
                .password("{bcrypt}$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG") // password
                .roles("DELETE")
                .build();

        // Пользователь с несколькими ролями (READ и WRITE)
        UserDetails userAdmin = User.builder()
                .username("admin")
                .password("{bcrypt}$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG") // password
                .roles("READ", "WRITE", "DELETE")
                .build();

        return new InMemoryUserDetailsManager(userRead, userWrite, userDelete, userAdmin);
    }
}