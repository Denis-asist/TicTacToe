package com.ttt.di.security;

import com.ttt.datasource.model.MyUser;
import com.ttt.datasource.repository.impl.UserRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class myUserDetailsService implements UserDetailsService {

    private final UserRepository repo;

    public myUserDetailsService(UserRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MyUser u = repo.findByLogin(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return User.withUsername(u.getLogin())
                .password(u.getPassword())

                // todo ap 4/10 needed? remove?
//                .disabled(!u.isEnabled())
//                .accountLocked(!u.isAccountNonLocked())
//                .authorities(loadAuthorities(u))   // см. п.4
                .build();
    }

    // todo ap 4/10 needed? remove?
//    private Collection<? extends GrantedAuthority> loadAuthorities(MyUser u) {
//        // например, из таблицы roles или из поля
//        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
//    }
}
