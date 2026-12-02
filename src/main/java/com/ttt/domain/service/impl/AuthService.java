package com.ttt.domain.service.impl;

import com.ttt.datasource.model.MyUser;
import com.ttt.domain.service.UserService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public UUID authorize(String authHeader) {
        // проверка на нуллы
        if (authHeader == null || authHeader.isBlank()) {
            return null;
        }

        // Basic 5р24л5гш453рг3
        // Отрезаем слово Basic
        String base64Part = authHeader.startsWith("Basic ")
                ? authHeader.substring("Basic ".length()).trim()
                : authHeader.trim();

        // Расшифровываем строку уже без Basic
        String loginAndPass;
        try {
            loginAndPass = new String(Base64.getDecoder().decode(base64Part), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return null;
        }



        // login:pass
        // узнаём индекс двоеточия
        int twoDotsIndex = loginAndPass.indexOf(':');
        if (twoDotsIndex < 0) {
            return null;
        }

        // кидаем логин и пасс по разным переменным
        String login = loginAndPass.substring(0, twoDotsIndex);
        String password = loginAndPass.substring(twoDotsIndex + 1);

        // получаем юзера по логину (у другого сервиса)
        // AuthController -> [[[AuthService -> UserService]]] -> UserRepository ----> database
        Optional<MyUser> userOpt = userService.getUserByLogin(login);
        if (userOpt.isEmpty()) {
            return null;
        }



        MyUser myUser = userOpt.get();
        if (!myUser.getPassword().equals(password)) {
            return null;
        }

        return myUser.getUUID();
    }
}
