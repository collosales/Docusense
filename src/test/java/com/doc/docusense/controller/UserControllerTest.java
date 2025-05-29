package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.User;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;
    @Mock
    private UserService userService;
    @Mock
    private JwtTokenUtil jwtUtil;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserController control;

    private User user;
    private User user2;

    @BeforeEach
    void setup() {
        user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setAdmin(true);
        user.setVerified(true);
        user.setId((long) 0);
        user2 = new User("TudorComan@gmail.com", "Tudor", "Coman", "+123456789", "Delft", Dept.TECHNICAL, "CEO", "hashpassword@123");
        mockMvc = MockMvcBuilders.standaloneSetup(control).build();
    }

    @Test
    void createUserByAdmin() {
    }

    @Test
    void createUser() {
    }

    @Test
    void registerUser() {
    }

    @Test
    void login() {
    }

    @Test
    void checkAuthStatus() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(true);
            when(jwtUtil.extractEmail(token)).thenReturn(email);
            when(userService.findByEmail(email)).thenReturn(Optional.of(user));

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.authenticated").value(true))
                    .andExpect(jsonPath("$.email").value(email))
                    .andExpect(jsonPath("$.userId").value(user.getId()))
                    .andExpect(jsonPath("$.isAdmin").value(user.isAdmin()));

            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, times(1)).extractEmail(token);
            verify(userService, times(1)).findByEmail(email);
        }
    }

    @Test
    void checkAuthStatusNullToken() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = null;
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value("Token does not exist or it could not be validated"));

            verify(jwtUtil, never()).validateToken(token);
            verify(jwtUtil, never()).extractEmail(token);
            verify(userService, never()).findByEmail(email);

        }
    }

    @Test
    void checkAuthStatusValidationNot() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(false);

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value("Token does not exist or it could not be validated"));

            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, never()).extractEmail(token);
            verify(userService, never()).findByEmail(email);

        }
    }

    @Test
    void checkAuthStatusNOUser() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(true);
            when(jwtUtil.extractEmail(token)).thenReturn(email);
            when(userService.findByEmail(email)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value("user does not exist or is not verified"));

            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, times(1)).extractEmail(token);
            verify(userService, times(1)).findByEmail(email);
        }
    }

    @Test
    void checkAuthStatusException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(true);
            when(jwtUtil.extractEmail(token)).thenReturn(email);
            when(userService.findByEmail(email)).thenThrow(new Exception("normal error with an unknown cause"));

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value( "ERROR: Auth status check failed: " + "normal error with an unknown cause"));

            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, times(1)).extractEmail(token);
            verify(userService, times(1)).findByEmail(email);
        }
    }

    @Test
    void getAllUsers() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(true);
            when(jwtUtil.extractEmail(token)).thenReturn(email);
            when(userService.findByEmail(email)).thenReturn(Optional.of(user));
            when(userService.getAllUsers()).thenReturn(testList);
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.users").isArray())
                    .andExpect(jsonPath("$.users.length()").value(2))
                    .andExpect(jsonPath("$.users[0].email").value(email))
                    .andExpect(jsonPath("$.users[0].firstName").value("Harsh"))
                    .andExpect(jsonPath("$.users[1].email").value("TudorComan@gmail.com"))
                    .andExpect(jsonPath("$.users[1].firstName").value("Tudor"))
                    .andReturn();
            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, times(1)).extractEmail(token);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, times(1)).getAllUsers();
        }
    }

    @Test
    void getAllUsersNoValidationToken() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(any())).thenReturn(false);
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Authentication required"));
            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, never()).extractEmail(token);
            verify(userService, never()).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersNullToken() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String token = null;
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Authentication required"));
            verify(jwtUtil, never()).validateToken(token);
            verify(jwtUtil, never()).extractEmail(token);
            verify(userService, never()).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersEmpty() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(true);
            when(jwtUtil.extractEmail(token)).thenReturn(email);
            when(userService.findByEmail(email)).thenReturn(Optional.empty());
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Admin privileges required"));
            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, times(1)).extractEmail(token);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersNotAdminUser() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(true);
            when(jwtUtil.extractEmail(token)).thenReturn(email);
            when(userService.findByEmail(email)).thenReturn(Optional.of(user2));
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Admin privileges required"));
            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, times(1)).extractEmail(token);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersException() throws Exception{
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String token = "token";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(token);

            when(jwtUtil.validateToken(token)).thenReturn(true);
            when(jwtUtil.extractEmail(token)).thenReturn(email);
            when(userService.findByEmail(email)).thenReturn(Optional.of(user));
            when(userService.getAllUsers()).thenThrow(new Exception("normal error with an unknown cause"));
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value( "Get all users failed: " + "normal error with an unknown cause"));
            verify(jwtUtil, times(1)).validateToken(token);
            verify(jwtUtil, times(1)).extractEmail(token);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, times(1)).getAllUsers();
        }
    }


    @Test
    void getUserByEmail() {
    }


}