package com.ttt.di.security;

import com.ttt.domain.service.impl.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class AuthFilter extends GenericFilterBean {

    private final AuthService authService;

    public AuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;


//        chain.doFilter(request, response);

//      todo ap 8/10 включить, снять комменты



        if (((HttpServletRequest)request).getRequestURI().equals("/auth/sign-up") ||
                ((HttpServletRequest)request).getRequestURI().equals("/auth/sign-in")) {
            chain.doFilter(request, response);
            return;
        }

        // Достаём заголовок Authorization: base64(login:password)
        String authHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);

        // Валидируем логин и пароль через AuthService
        UUID userId = authService.authorize(authHeader);

        if (userId == null) {
            // Валидация не прошла — возвращаем 401 и НЕ выполняем запрос



//            httpResponse.setStatus(401);
////            httpResponse.setContentType("application/json");
////            httpResponse.setCharacterEncoding("UTF-8");
////            httpResponse.getWriter().write(
////                    "{\"error\":\"Unauthorized\",\"message\":\"Неверный логин или пароль\"}"
////            );
//            return;

            httpResponse.setHeader("WWW-Authenticate", "Basic realm=\"api\"");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        } else {
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userId, null, List.of());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // Валидация прошла — прокидываем userId дальше и выполняем запрос
        httpRequest.setAttribute("userId", userId);
        chain.doFilter(request, response);
        }
}