package com.ttt.domain.service.impl;

import com.ttt.datasource.model.User;
import com.ttt.datasource.repository.impl.UserRepository;
import com.ttt.domain.service.UserService;
import com.ttt.web.model.SignUpRequest;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    @Override
    public boolean signUp(SignUpRequest request) {
        String login = request.getLogin();
        String password = request.getPassword();

        User user = new User(login,password);
        userRepository.save(user);
        return true;
    }


    public Optional<User> getUserByLogin(String login) {
        Optional<User> userOptional = userRepository.findByLogin(login);
        return userOptional;
    }
}