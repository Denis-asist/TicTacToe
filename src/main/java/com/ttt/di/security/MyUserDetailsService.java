package com.ttt.di.security;

import com.ttt.datasource.model.MyUser;
import com.ttt.datasource.repository.impl.UserRepository;
import com.ttt.domain.model.SimpleUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailsService implements UserDetailsService {

    private final UserRepository repo;

    public MyUserDetailsService(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MyUser u = repo.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new SimpleUser(u.getId(), u.getLogin(), u.getPassword());
    }

    // todo ap 4/10 needed? remove?
//    private Collection<? extends GrantedAuthority> loadAuthorities(MyUser u) {
//        // например, из таблицы roles или из поля
//        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
//    }
}


// todo ap 6/10 roles?
