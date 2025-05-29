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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    void registerUser() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": "harshmishra@gmail.com",
              "password": "wordertoken1@",
              "confirmPassword": "wordertoken1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
            newUser.setId((long) 0);
            String token = "token";
            when(userService.findByEmail(anyString())).thenReturn(Optional.empty(), Optional.of(newUser));

            when(userService.registerNewUser(any())).thenReturn(newUser);
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("User registered successfully. Please verify your email."))
                    .andExpect(jsonPath("$.email").value("harshmishra@gmail.com"))
                    .andExpect(jsonPath("$.userId").value(newUser.getId()));

            verify(userService, times(1)).registerNewUser(any());
            verify(userService, times(2)).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void registerUserNotEqualPasswords() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": "harshmishra@gmail.com",
              "password": "wordertoken1@",
              "confirmPassword": "wordetoken1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            String token = "token";

            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Passwords do not match"));


            verify(userService, never()).registerNewUser(any());
            verify(userService, never()).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void registerUserNullEmail() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": null,
              "password": "wordertoken1@",
              "confirmPassword": "wordertoken1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            String token = "token";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Email is required"));


            verify(userService, never()).registerNewUser(any());
            verify(userService, never()).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void registerUserEmailEmpty() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": " ",
              "password": "wordertoken1@",
              "confirmPassword": "wordertoken1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            String token = "token";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Email is required"));


            verify(userService, never()).registerNewUser(any());
            verify(userService, never()).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void registerUserExistNotVerified() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": "harshmishra@gmail.com",
              "password": "wordertoken1@",
              "confirmPassword": "wordertoken1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
            newUser.setId((long) 0);
            String token = "token";
            when(userService.findByEmail(anyString())).thenReturn(Optional.of(newUser));
            doNothing().when(userService).saveUser(any());

            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Verification email resent"));

            verify(userService, never()).registerNewUser(any());
            verify(userService, times(1)).findByEmail(anyString());
            verify(userService, times(1)).saveUser(any());
        }
    }

    @Test
    void registerUserExistVerified() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
                    {
                      "firstName": "Harry",
                      "surname": "Mister",
                      "email": "harshmishra@gmail.com",
                      "password": "wordertoken1@",
                      "confirmPassword": "wordertoken1@",
                      "phoneNumber": "+123456789",
                      "officeLocation": "Delft",
                      "companyRole": "CFO",
                      "dept": "LEGAL"
                    }
                    """;
            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft", Dept.LEGAL, "CFO", "hashedpassword123");
            newUser.setId((long) 0);
            newUser.setVerified(true);
            String token = "token";
            when(userService.findByEmail(anyString())).thenReturn(Optional.of(newUser));
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("User already registered and verified"));

            verify(userService, never()).registerNewUser(any());
            verify(userService, times(1)).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void registerUserNotSaved() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": "harshmishra@gmail.com",
              "password": "wordertoken1@",
              "confirmPassword": "wordertoken1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
            newUser.setId((long) 0);
            String token = "token";
            when(userService.findByEmail(anyString())).thenReturn(Optional.empty(), Optional.empty());

            when(userService.registerNewUser(any())).thenReturn(newUser);
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Registration failed: User not saved"));

            verify(userService, times(1)).registerNewUser(any());
            verify(userService, times(2)).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void registerUserException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": "harshmishra@gmail.com",
              "password": "wordertoken1@",
              "confirmPassword": "wordertoken1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;

            String token = "token";
            when(userService.findByEmail(anyString())).thenThrow(new Exception("normal error with an unknown cause"));
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(token);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Registration failed: " + "normal error with an unknown cause"));

            verify(userService, never()).registerNewUser(any());
            verify(userService, times(1)).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void login() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "token";
            String password = "wordertoken1@";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(email))
                    .thenReturn(token);

            when(userService.authenticate(email, password)).thenReturn(user);

            mockMvc.perform(post("/api/users/login")
                            .queryParam("email", email)
                            .queryParam("password", password)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Login successful"))
                    .andExpect(jsonPath("$.token").value(token))
                    .andExpect(jsonPath("$.user.email").value(email))
                    .andExpect(jsonPath("$.user.id").value(user.getId()))
                    .andExpect(jsonPath("$.user.isAdmin").value(user.isAdmin()));

            verify(userService, times(1)).authenticate(email, password);
        }
    }

    @Test
    void loginNullUser() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "token";
            String password = "wordertoken1@";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(email))
                    .thenReturn(token);

            when(userService.authenticate(email, password)).thenReturn(null);

            mockMvc.perform(post("/api/users/login")
                            .queryParam("email", email)
                            .queryParam("password", password)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid credentials"));

            verify(userService, times(1)).authenticate(email, password);
        }
    }

    @Test
    void loginException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String token = "token";
            String password = "wordertoken1@";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(email))
                    .thenReturn(token);

            when(userService.authenticate(email, password)).thenThrow(new Exception("normal error with an unknown cause"));

            mockMvc.perform(post("/api/users/login")
                            .queryParam("email", email)
                            .queryParam("password", password)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Login failed: " + "normal error with an unknown cause"));

            verify(userService, times(1)).authenticate(email, password);
        }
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