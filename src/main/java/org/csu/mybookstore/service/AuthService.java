package org.csu.mybookstore.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.csu.mybookstore.dto.ProfileForm;
import org.csu.mybookstore.dto.RegisterForm;
import org.csu.mybookstore.entity.User;
import org.csu.mybookstore.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 认证与账号服务：注册、登录校验、资料与密码修改。
 * 只依赖 UserMapper 与密码散列器，不涉及 HTTP 与 Session。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterForm form) {
        Long exists = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, form.getUsername()));
        if (exists != null && exists > 0) {
            throw new IllegalArgumentException("该账号已被注册，换一个试试");
        }
        User user = new User();
        user.setUsername(form.getUsername());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setDisplayName(hasText(form.getDisplayName()) ? form.getDisplayName().trim() : form.getUsername());
        user.setStatus(1);
        user.setIsAdmin(0);
        user.setEmail(hasText(form.getEmail()) ? form.getEmail().trim() : null);
        userMapper.insert(user);
        return user;
    }

    public User authenticate(String username, String rawPassword) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("账号或密码不正确");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new IllegalStateException("账号已被禁用，请联系管理员");
        }
        return user;
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(userMapper.selectById(id));
    }

    @Transactional
    public void updateProfile(Long userId, ProfileForm form) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setDisplayName(hasText(form.getDisplayName()) ? form.getDisplayName().trim() : user.getUsername());
        user.setEmail(hasText(form.getEmail()) ? form.getEmail().trim() : null);
        user.setPhone(hasText(form.getPhone()) ? form.getPhone().trim() : null);
        user.setUpdateAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("当前密码不正确");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("新密码不能与当前密码相同");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}