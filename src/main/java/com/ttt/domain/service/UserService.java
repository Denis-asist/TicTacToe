package com.ttt.domain.service;

import com.ttt.datasource.model.User;
import com.ttt.web.model.SignUpRequest;

import java.util.Optional;
import java.util.UUID;

public interface UserService {

    boolean signUp(SignUpRequest request);
    public Optional<User> getUserByLogin(String login);
}
