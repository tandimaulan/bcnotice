package com.kyi.bc.notice.service.auth.impl;

import com.kyi.bc.notice.mapper.auth.UserMapper;
import com.kyi.bc.notice.model.auth.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return buildPrincipal(userMapper.findByUsernameOrEmail(username));
    }

    public UserDetails loadUserByUserId(Long userId) {
        return buildPrincipal(userMapper.findById(userId));
    }

    private UserDetails buildPrincipal(User user) {
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return new UserPrincipal(user);
    }
}
