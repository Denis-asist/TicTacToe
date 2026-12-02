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

        // кастинг для доступа к методам
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;



//      todo ap 8/10 включить, снять комменты

        // Достаём заголовок Authorization: base64(login:password)
        String authHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);

        // Валидируем логин и пароль через AuthService
        UUID userId = authService.authorize(authHeader);

            // свободный доступ к регистрации и аутентификации
        if (httpRequest.getRequestURI().equals("/auth/sign-up") ||
                httpRequest.getRequestURI().equals("/auth/sign-in")) {
            chain.doFilter(request, response);      // зелёный свет
            return;
        }

        if (httpRequest.getRequestURI().equals("/auth/login")) {
            httpResponse.setHeader("WWW-Authenticate", "Basic realm=\"api-" + System.currentTimeMillis() + "\"");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);    // красный свет
            return;
        }




        // если в базе данных нет такого пользователя
        if (userId == null) {
            // Валидация НЕ прошла — возвращаем 401 и НЕ выполняем запрос
            httpResponse.setHeader("WWW-Authenticate", "Basic realm=\"api\"");
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);    // красный свет
            return;
        }

        // если же авторизация прошла успешно

        // !!!
        // кидаем наш uuid в контекст секюрити, для последующего извлечения в GameServiceImpl чтобы уже в другом классе потом проверить чей ход (метод gameService.updateAndGetUpdatedGame())
        // это НЕ проверка
        // кладём в объект authentication наш userId
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                userId, null, List.of());

        // кладём в объект SecurityContext наш authentication, в котором уже теперь лежит userId
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Валидация прошла — прокидываем userId дальше и выполняем запрос
        httpRequest.setAttribute("userId", userId);
        chain.doFilter(request, response);      // зелёный свет
        }
}