//package com.ttt.di.security;
//
//import com.ttt.domain.service.impl.AuthService;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//public class SecurityConfig {
//
//    private final AuthService authService;
//
//    public SecurityConfig(AuthService authService) {
//        this.authService = authService;
//    }
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(csrf -> csrf.disable())
//                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth -> auth
//                                // ── публичные эндпоинты ──
//                        .requestMatchers("/auth/sign-up", "/getAllGames").permitAll() // todo ap
//                                // всё остальное — только с токеном
//                                .anyRequest().authenticated()
//                )
//                .addFilterAfter(new AuthFilter(authService), UsernamePasswordAuthenticationFilter.class);
//
//        return http.build();
//    }
//}
