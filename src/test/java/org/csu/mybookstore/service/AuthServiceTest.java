package org.csu.mybookstore.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.csu.mybookstore.dto.RegisterForm;
import org.csu.mybookstore.entity.User;
import org.csu.mybookstore.mapper.UserMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    /** 测试用低强度 BCrypt，加快执行速度 */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    private AuthService authService;

    @BeforeAll
    static void initMybatisPlusMetadata() {
        MybatisConfiguration configuration = new MybatisConfiguration();
        GlobalConfig globalConfig = GlobalConfigUtils.defaults();
        GlobalConfigUtils.setGlobalConfig(configuration, globalConfig);
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    @BeforeEach
    void setUp() {
        authService = new AuthService(userMapper, passwordEncoder);
    }

    @Test
    @DisplayName("用户名已存在时注册应抛出 IllegalArgumentException")
    void register_whenUsernameExists_throws() {
        when(userMapper.selectCount(any(Wrapper.class))).thenReturn(1L);

        RegisterForm form = new RegisterForm();
        form.setUsername("alice");
        form.setPassword("password123");

        assertThatThrownBy(() -> authService.register(form))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("已被注册");
    }

    @Test
    @DisplayName("注册成功应保存 BCrypt 散列与默认状态")
    void register_success_storesHashedPasswordAndDefaults() {
        when(userMapper.selectCount(any(Wrapper.class))).thenReturn(0L);
        when(userMapper.insert(any(User.class))).thenReturn(1);

        RegisterForm form = new RegisterForm();
        form.setUsername("alice");
        form.setPassword("password123");

        authService.register(form);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getPassword()).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", saved.getPassword())).isTrue();
        assertThat(saved.getStatus()).isEqualTo(1);
        assertThat(saved.getIsAdmin()).isEqualTo(0);
        assertThat(saved.getDisplayName()).isEqualTo("alice");
    }

    @Test
    @DisplayName("密码不匹配时登录应抛出 IllegalArgumentException")
    void authenticate_whenPasswordWrong_throws() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setStatus(1);
        user.setIsAdmin(0);
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);

        assertThatThrownBy(() -> authService.authenticate("alice", "wrong-pass"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("账号或密码");
    }

    @Test
    @DisplayName("账号被禁用时登录应抛出 IllegalStateException")
    void authenticate_whenDisabled_throws() {
        User user = new User();
        user.setUsername("alice");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setStatus(0);
        user.setIsAdmin(0);
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);

        assertThatThrownBy(() -> authService.authenticate("alice", "password123"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("禁用");
    }

    @Test
    @DisplayName("凭证正确时登录成功并返回用户")
    void authenticate_whenValid_returnsUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setStatus(1);
        user.setIsAdmin(1);
        when(userMapper.selectOne(any(Wrapper.class))).thenReturn(user);

        User result = authService.authenticate("alice", "password123");

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("alice");
    }
}