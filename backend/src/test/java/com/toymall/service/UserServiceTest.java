package com.toymall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.toymall.common.BusinessException;
import com.toymall.common.JwtUtil;
import com.toymall.dto.LoginRequest;
import com.toymall.dto.RegisterRequest;
import com.toymall.dto.UserInfoVO;
import com.toymall.entity.User;
import com.toymall.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    private UserService userService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private User testUser;
    private String hashedPassword;

    @BeforeEach
    void setUp() throws Exception {
        hashedPassword = passwordEncoder.encode("password123");
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword(hashedPassword);
        testUser.setNickname("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus(true);
        testUser.setCreatedAt(LocalDateTime.now());

        userService = new UserService(jwtUtil);

        Field baseMapperField = UserService.class.getSuperclass().getDeclaredField("baseMapper");
        baseMapperField.setAccessible(true);
        baseMapperField.set(userService, userMapper);
    }

    @Test
    void login_WhenCredentialsValid_ShouldReturnTokenAndUserInfo() {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(jwtUtil.generateToken(1L, "testuser")).thenReturn("mock-jwt-token");

        var result = userService.login(request);

        assertNotNull(result);
        assertEquals("mock-jwt-token", result.get("token"));
        assertNotNull(result.get("userInfo"));
        verify(jwtUtil, times(1)).generateToken(1L, "testuser");
    }

    @Test
    void login_WhenUserNotFound_ShouldThrowException() {
        LoginRequest request = new LoginRequest();
        request.setUsername("nonexistent");
        request.setPassword("password123");

        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.login(request));

        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    void login_WhenPasswordIncorrect_ShouldThrowException() {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.login(request));

        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    void login_WhenUserDisabled_ShouldThrowException() {
        testUser.setStatus(false);
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.login(request));

        assertEquals("账号已被禁用", exception.getMessage());
    }

    @Test
    void register_WhenUsernameNotExists_ShouldRegisterSuccessfully() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setPassword("password123");
        request.setEmail("new@example.com");

        when(userMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(false);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(10L);
            return 1;
        });
        when(jwtUtil.generateToken(any(Long.class), anyString())).thenReturn("mock-jwt-token");

        var result = userService.register(request);

        assertNotNull(result);
        assertEquals("mock-jwt-token", result.get("token"));
        assertNotNull(result.get("userInfo"));
        verify(userMapper, times(1)).insert(any(User.class));
    }

    @Test
    void register_WhenUsernameExists_ShouldThrowException() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("existinguser");
        request.setPassword("password123");

        when(userMapper.exists(any(LambdaQueryWrapper.class))).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.register(request));

        assertEquals("用户名已存在", exception.getMessage());
    }

    @Test
    void getUserInfo_WhenUserExists_ShouldReturnUserInfo() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        UserInfoVO result = userService.getUserInfo(1L);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("测试用户", result.getNickname());
    }

    @Test
    void getUserInfo_WhenUserNotExists_ShouldThrowException() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.getUserInfo(999L));

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void updateUserInfo_WhenUserExists_ShouldUpdateSuccessfully() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        UserInfoVO updateVO = new UserInfoVO();
        updateVO.setNickname("新昵称");
        updateVO.setEmail("newemail@example.com");

        UserInfoVO result = userService.updateUserInfo(1L, updateVO);

        assertNotNull(result);
        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    void updateUserInfo_WhenUserNotExists_ShouldThrowException() {
        when(userMapper.selectById(999L)).thenReturn(null);

        UserInfoVO updateVO = new UserInfoVO();
        updateVO.setNickname("新昵称");

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.updateUserInfo(999L, updateVO));

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void changePassword_WhenOldPasswordCorrect_ShouldChangeSuccessfully() {
        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        assertDoesNotThrow(() -> userService.changePassword(1L, "password123", "newpassword456"));

        verify(userMapper, times(1)).updateById(any(User.class));
    }

    @Test
    void changePassword_WhenOldPasswordIncorrect_ShouldThrowException() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.changePassword(1L, "wrongpassword", "newpassword456"));

        assertEquals("原密码错误", exception.getMessage());
    }

    @Test
    void changePassword_WhenUserNotExists_ShouldThrowException() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
            () -> userService.changePassword(999L, "password123", "newpassword456"));

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    void getUserList_ShouldReturnPaginatedUsers() {
        Page<User> mockPage = new Page<>(1, 10);
        mockPage.setRecords(java.util.Arrays.asList(testUser));
        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        IPage<User> result = userService.getUserList(1, 10, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    void getUserList_WithKeyword_ShouldFilterUsers() {
        Page<User> mockPage = new Page<>(1, 10);
        mockPage.setRecords(java.util.Arrays.asList(testUser));
        when(userMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);

        IPage<User> result = userService.getUserList(1, 10, "test");

        assertNotNull(result);
        verify(userMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }
}
