package com.kyi.bc.notice.service.auth.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kyi.bc.notice.dto.auth.ProfileResponse;
import com.kyi.bc.notice.dto.auth.UpdateProfileRequest;
import com.kyi.bc.notice.exception.BusinessException;
import com.kyi.bc.notice.mapper.auth.UserMapper;
import com.kyi.bc.notice.model.auth.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {
    @Mock
    private UserMapper userMapper;
    @InjectMocks
    private ProfileServiceImpl service;

    @Test
    void updatesCurrentUsersProfile() {
        User user = user(7L, "old@example.com");
        when(userMapper.findById(7L)).thenReturn(user);

        ProfileResponse response = service.updateProfile(7L,
                new UpdateProfileRequest(" New Name ", " NEW@EXAMPLE.COM "));

        assertThat(response.getFullName()).isEqualTo("New Name");
        assertThat(response.getEmail()).isEqualTo("new@example.com");
        verify(userMapper).updateProfile(user);
    }

    @Test
    void rejectsEmailOwnedByAnotherUser() {
        when(userMapper.findById(7L)).thenReturn(user(7L, "old@example.com"));
        when(userMapper.findByEmail("used@example.com")).thenReturn(user(8L, "used@example.com"));

        assertThatThrownBy(() -> service.updateProfile(7L,
                new UpdateProfileRequest("Name", "used@example.com")))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo("EMAIL_ALREADY_USED");
    }

    private User user(Long id, String email) {
        User user = new User();
        user.setId(id);
        user.setUsername("user" + id);
        user.setFullName("User");
        user.setEmail(email);
        user.setActive(true);
        return user;
    }
}
