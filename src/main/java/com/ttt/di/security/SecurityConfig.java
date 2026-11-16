package com.ttt.di.security;

import com.ttt.domain.service.impl.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final AuthService authService;

    public SecurityConfig(AuthService authService) {
        this.authService = authService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/auth/sign-up", "/auth/sign-in", "/index.html").permitAll())
//                        // ── статика: страница логина и ресурсы ──
//                        .requestMatchers(
//                                "/login_custom.html"
//                        ).permitAll()
                        // всё остальное — только с токеном
//                        .anyRequest().authenticated())
//                .formLogin(form -> form
////                        .loginPage("/login.html")
////                        .loginProcessingUrl("/login_custom.html")
////                        .usernameParameter("username")
////                        .passwordParameter("password")
////                        .defaultSuccessUrl("/", true)  // ← редирект после логина
////                        .failureUrl("/login_custom.html?error")
//                        .permitAll()
//                )
                .addFilterAfter(new AuthFilter(authService), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new PlainTextPasswordEncoder();   // или NoOpPasswordEncoder, если есть в 7.x
    }
}