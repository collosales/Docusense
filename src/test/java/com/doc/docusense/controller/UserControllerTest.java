package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.SignatureRepository;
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
import java.util.NoSuchElementException;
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
    private SignatureRepository signatureRepository;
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

    //fix the method!
//    @Test
//    void createUserByAdmin() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            newUser.setId((long) 123);
//            String tokenharsh = "tokenharsh";
//            //when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.empty());
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            when(passwordEncoder.encode(any())).thenReturn(newUser.getHashPassword());
//            doNothing().when(userService).saveUser(any());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isCreated())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.message").value("User created successfully"))
//                    .andExpect(jsonPath("$.userId").value(newUser.getId()))
//                    .andExpect(jsonPath("$.userEmail").value("harshmishra@gmail.com"))
//                    .andExpect(jsonPath("$.createdBy").value(user.getEmail()));
//
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(userService, times(1)).saveUser(any());
//            verify(passwordEncoder, times(1)).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNullToken() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = null;
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - no tokenharsh found"));
//
//            verify(userService, never()).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, never()).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNotValidated() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(jwtUtil.validateToken(anyString())).thenReturn(false);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - invalid tokenharsh"));
//
//            verify(userService, never()).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//
//    @Test
//    void createUserByAdminNullEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(null);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            verify(userService, never()).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminEmptyEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(" ");
//
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().is(500))
//                    .andExpect(jsonPath("$.success").value(false));
//                   // .andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            verify(userService, never()).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            //verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNoUser() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn( Optional.empty());
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().is(500))
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not found"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            //verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNotAdmin() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            user.setAdmin(false);
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.empty());
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Only admins can create users"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            //verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNullDTOEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": null,
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Email is required"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminEmptydtoEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "  ",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Email is required"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNullFirstName() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": null,
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("First name is required"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminEmptyFirstName() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "  ",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("First name is required"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNullPassword() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": null,
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Password is required"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminEmptyPassword() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "  ",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Password is required"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminNullDepartment() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": null
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Department is required"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminUnvalidFormatEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Invalid email format"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminWeakPassword() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "a",
//              "confirmPassword": "a",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Password does not meet security requirements"));
//
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminUserAlreadyExists() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            newUser.setId((long) 123);
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.of(newUser));
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isConflict())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User with this email already exists"));
//
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//            verify(passwordEncoder, never()).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminException() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            newUser.setId((long) 123);
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.empty());
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            when(passwordEncoder.encode(any())).thenReturn(newUser.getHashPassword());
//            Mockito.doThrow(new NoSuchElementException()).when(userService).saveUser(any());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isInternalServerError())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User creation failed due to server error"));
//
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(userService, times(1)).saveUser(any());
//            verify(passwordEncoder, times(1)).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void createUserByAdminDataIntegrityException() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "Wordertokenharsh1@",
//              "confirmPassword": "Wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            newUser.setId((long) 123);
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.empty());
//            when(jwtUtil.validateToken(anyString())).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            when(passwordEncoder.encode(any())).thenReturn(newUser.getHashPassword());
//            Mockito.doThrow(new DataIntegrityViolationException("")).when(userService).saveUser(any());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/create")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isConflict())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value( "User creation failed due to data conflict"));
//
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(userService, times(1)).saveUser(any());
//            verify(passwordEncoder, times(1)).encode(any());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void delete() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.of(deleteUser));
//            when(signatureRepository.findAllByPersonsEmail(anyString())).thenReturn(Collections.emptyList());
//            doNothing().when(userService).deleteByEmail(anyString());
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.message").value("User deleted."));
//
//            verify(userService, times(1)).deleteByEmail(anyString());
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, times(1)).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteNullToken() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = null;
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - no tokenharsh found"));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, never()).validateToken(anyString());
//            verify(signatureRepository, never()).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteInvalidToken() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(false);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - invalid tokenharsh"));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, never()).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteNullUserEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(null);
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, never()).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteUserEmailBlank() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn("");
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, never()).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteEmptyUser() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            when(userService.findByEmail(anyString())).thenReturn(Optional.empty());
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not found"));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, never()).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteNotUserAdmin() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            user.setAdmin(false);
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Only admins can delete users"));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, times(1)).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, never()).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteUserNotInDatabase() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.empty());
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not in database."));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, never()).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void deleteUserLinked() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User deleteUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            deleteUser.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.of(deleteUser));
//            when(signatureRepository.findAllByPersonsEmail(anyString())).thenReturn(List.of(new Signature(null, Dept.FINANCIAL)));
//
//            mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Documents are still linked to account."));
//
//            verify(userService, never()).deleteByEmail(anyString());
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(jwtUtil, times(1)).validateToken(anyString());
//            verify(signatureRepository, times(1)).findAllByPersonsEmail(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemote() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(true);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.of(userDeactivatePromoteDemote), Optional.of(user), Optional.of(userDeactivatePromoteDemote), Optional.of(user), Optional.of(userDeactivatePromoteDemote));
//            doNothing().when(userService).saveUser(userDeactivatePromoteDemote);
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.message").value("User deactivated"));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.message").value("User promoted!"));
//
//            //demote
//            userDeactivatePromoteDemote.setAdmin(true);
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.message").value("User demoted."));
//
//
//            verify(userService, times(3)).saveUser(any());
//            verify(userService, times(6)).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteNullToken() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = null;
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(true);
//
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - no tokenharsh found"));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - no tokenharsh found"));
//
//            //demote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - no tokenharsh found"));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, never()).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteInvalidToken() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(true);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(false);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - invalid tokenharsh"));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - invalid tokenharsh"));
//
//            //demote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Authentication required - invalid tokenharsh"));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteNullEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(true);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(null);
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            //demote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteBlankEmail() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(true);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn("");
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            //demote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isUnauthorized())
//                    .andExpect(jsonPath("$.success").value(false));
//                    //.andExpect(jsonPath("$.message").value("Invalid authentication tokenharsh"));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, never()).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteEmpty() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(true);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            when(userService.findByEmail(anyString())).thenReturn(Optional.empty());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not found"));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not found"));
//
//            //demote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not found"));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, times(3)).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteNotAdminUser() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(true);
//            user.setAdmin(false);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user));
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Only admins can deactivate accounts"));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Only admins can promote accounts"));
//
//            //demote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isForbidden())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("Only admins can demote accounts"));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, times(3)).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteActiveAdminNotAdminUser() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.of(userDeactivatePromoteDemote), Optional.of(user), Optional.of(userDeactivatePromoteDemote), Optional.of(user), Optional.of(userDeactivatePromoteDemote));
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            //deactivate
//            userDeactivatePromoteDemote.setActive(false);
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User already deactivated"));
//
//            //promote
//            userDeactivatePromoteDemote.setAdmin(true);
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User already admin."));
//
//            //demote
//            userDeactivatePromoteDemote.setAdmin(false);
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User already not admin."));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, times(6)).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }
//
//    @Test
//    void userDeactivatePromoteDemoteNotInDatabase() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String tokenharsh = "tokenharsh";
//
//            User userDeactivatePromoteDemote = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            userDeactivatePromoteDemote.setId((long) 123);
//            userDeactivatePromoteDemote.setActive(false);
//
//            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
//            when(userService.findByEmail(anyString())).thenReturn(Optional.of(user), Optional.empty(), Optional.of(user), Optional.empty(), Optional.of(user), Optional.empty());
//            mockedStatic.when(() -> JwtTokenUtil.extractToken(any()))
//                    .thenReturn(tokenharsh);
//            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
//                    .thenReturn(user.getEmail());
//
//            //deactivate
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/deactivate")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not in database."));
//
//            //promote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/promote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not in database."));
//
//            //demote
//            mockMvc.perform(MockMvcRequestBuilders.put("/api/users/demote")
//                            .param("userId", "harshmishra@gmail.com")
//                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenharsh))
//                    .andExpect(status().isBadRequest())
//                    .andExpect(jsonPath("$.success").value(false))
//                    .andExpect(jsonPath("$.message").value("User not in database."));
//
//            verify(userService, never()).saveUser(any());
//            verify(userService, times(6)).findByEmail(anyString());
//            verify(jwtUtil, times(3)).validateToken(anyString());
//        }
//    }

    // how to test this if id is not auto-generated?
//    @Test
//    void registerUser() throws Exception {
//        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
//            String userDTOJson = """
//            {
//              "firstName": "Harry",
//              "surname": "Mister",
//              "email": "harshmishra@gmail.com",
//              "password": "wordertokenharsh1@",
//              "confirmPassword": "wordertokenharsh1@",
//              "phoneNumber": "+123456789",
//              "officeLocation": "Delft",
//              "companyRole": "CFO",
//              "dept": "LEGAL"
//            }
//            """;
//            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
//            newUser.setId((long) 0);
//            String tokenharsh = "tokenharsh";
//            when(userService.findByEmail(anyString())).thenReturn(Optional.empty(), Optional.of(newUser));
//
//            when(userService.registerNewUser(any())).thenReturn(newUser);
//            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
//                    .thenReturn(tokenharsh);
//
//            mockMvc.perform(post("/api/users/register")
//                            .contentType(MediaType.APPLICATION_JSON)
//                            .content(userDTOJson))
//                    .andExpect(status().isOk())
//                    .andExpect(jsonPath("$.success").value(true))
//                    .andExpect(jsonPath("$.message").value("User registered successfully. Please verify your email."))
//                    .andExpect(jsonPath("$.email").value("harshmishra@gmail.com"))
//                    .andExpect(jsonPath("$.userId").value(newUser.getId()));
//
//            verify(userService, times(1)).registerNewUser(any());
//            verify(userService, times(2)).findByEmail(anyString());
//            verify(userService, never()).saveUser(any());
//        }
//    }

    @Test
    void registerUserNotEqualPasswords() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String userDTOJson = """
            {
              "firstName": "Harry",
              "surname": "Mister",
              "email": "harshmishra@gmail.com",
              "password": "wordertokenharsh1@",
              "confirmPassword": "wordetokenharsh1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            String tokenharsh = "tokenharsh";

            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(tokenharsh);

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
              "password": "wordertokenharsh1@",
              "confirmPassword": "wordertokenharsh1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            String tokenharsh = "tokenharsh";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(tokenharsh);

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
              "password": "wordertokenharsh1@",
              "confirmPassword": "wordertokenharsh1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            String tokenharsh = "tokenharsh";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(tokenharsh);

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
              "password": "wordertokenharsh1@",
              "confirmPassword": "wordertokenharsh1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
            newUser.setId((long) 0);
            String tokenharsh = "tokenharsh";
            when(userService.findByEmail(anyString())).thenReturn(Optional.of(newUser));
            doNothing().when(userService).saveUser(any());

            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(tokenharsh);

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
                      "password": "wordertokenharsh1@",
                      "confirmPassword": "wordertokenharsh1@",
                      "phoneNumber": "+123456789",
                      "officeLocation": "Delft",
                      "companyRole": "CFO",
                      "dept": "LEGAL"
                    }
                    """;
            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft", Dept.LEGAL, "CFO", "hashedpassword123");
            newUser.setId((long) 0);
            newUser.setVerified(true);
            String tokenharsh = "tokenharsh";
            when(userService.findByEmail(anyString())).thenReturn(Optional.of(newUser));
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(tokenharsh);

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
              "password": "wordertokenharsh1@",
              "confirmPassword": "wordertokenharsh1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;
            User newUser = new User("harshmishra@gmail.com", "Harry", "Mister", "+123456789", "Delft",  Dept.LEGAL, "CFO", "hashedpassword123");
            newUser.setId((long) 0);
            String tokenharsh = "tokenharsh";
            when(userService.findByEmail(anyString())).thenReturn(Optional.empty());
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(tokenharsh);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Registration failed: User not saved properly"));

            verify(userService, never()).registerNewUser(any());
            verify(userService, times(1)).findByEmail(anyString());
            verify(userService, times(1)).saveUser(any());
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
              "password": "wordertokenharsh1@",
              "confirmPassword": "wordertokenharsh1@",
              "phoneNumber": "+123456789",
              "officeLocation": "Delft",
              "companyRole": "CFO",
              "dept": "LEGAL"
            }
            """;

            String tokenharsh = "tokenharsh";
            doThrow(new NoSuchElementException()).when(userService).findByEmail(anyString());
            mockedStatic.when(() -> JwtTokenUtil.generateToken(anyString()))
                    .thenReturn(tokenharsh);

            mockMvc.perform(post("/api/users/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(userDTOJson))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Registration failed: null"));

            verify(userService, never()).registerNewUser(any());
            verify(userService, times(1)).findByEmail(anyString());
            verify(userService, never()).saveUser(any());
        }
    }

    @Test
    void login() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = "tokenharsh";
            String password = "wordertokenharsh1@";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(email))
                    .thenReturn(tokenharsh);

            when(userService.authenticate(email, password)).thenReturn(user);

            mockMvc.perform(post("/api/users/login")
                            .queryParam("email", email)
                            .queryParam("password", password)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Login successful"))
                    .andExpect(jsonPath("$.token").value(tokenharsh))
                    .andExpect(jsonPath("$.user.email").value(email))
                    .andExpect(jsonPath("$.user.id").value(user.getId()))
                    .andExpect(jsonPath("$.user.isAdmin").value(user.isAdmin()));

            verify(userService, times(1)).authenticate(email, password);
        }
    }

    @Test
    void loginNotActive() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = "tokenharsh";
            String password = "wordertokenharsh1@";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(email))
                    .thenReturn(tokenharsh);

            user.setActive(false);
            when(userService.authenticate(email, password)).thenReturn(user);

            mockMvc.perform(post("/api/users/login")
                            .queryParam("email", email)
                            .queryParam("password", password)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Inactive user"));

            verify(userService, times(1)).authenticate(email, password);
        }
    }

    @Test
    void loginNullUser() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = "tokenharsh";
            String password = "wordertokenharsh1@";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(email))
                    .thenReturn(tokenharsh);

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
            String tokenharsh = "tokenharsh";
            String password = "wordertokenharsh1@";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.generateToken(email))
                    .thenReturn(tokenharsh);

            doThrow(new NoSuchElementException()).when(userService).authenticate(email, password);

            mockMvc.perform(post("/api/users/login")
                            .queryParam("email", email)
                            .queryParam("password", password)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Login failed: null"));

            verify(userService, times(1)).authenticate(email, password);
        }
    }

    @Test
    void checkAuthStatus() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenReturn(email);

            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
            when(userService.findByEmail(email)).thenReturn(Optional.of(user));

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.authenticated").value(true))
                    .andExpect(jsonPath("$.email").value(email))
                    .andExpect(jsonPath("$.userId").value(user.getId()))
                    .andExpect(jsonPath("$.isAdmin").value(user.isAdmin()));

            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, times(1)).findByEmail(email);
        }
    }

    @Test
    void checkAuthStatusNullToken() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = null;
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value("Token does not exist or could not be validated"));

            verify(jwtUtil, never()).validateToken(tokenharsh);
            verify(userService, never()).findByEmail(email);
        }
    }

    @Test
    void checkAuthStatusValidationNot() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);

            when(jwtUtil.validateToken(tokenharsh)).thenReturn(false);

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value("Token does not exist or could not be validated"));

            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, never()).findByEmail(email);
        }
    }

    @Test
    void checkAuthStatusNOUser() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenReturn(email);
            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
            when(userService.findByEmail(email)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value("user does not exist or is not verified"));

            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, times(1)).findByEmail(email);
        }
    }

    @Test
    void checkAuthStatusException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenReturn(email);
            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
            Mockito.doThrow(new NoSuchElementException()).when(userService).findByEmail(email);

            mockMvc.perform(get("/api/users/auth-status")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.authenticated").value(false))
                    .andExpect(jsonPath("$.message").value("ERROR: Auth status check failed: null"));

            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, times(1)).findByEmail(email);
        }
    }

    @Test
    void getAllUsers() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenReturn(email);
            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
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
            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, times(1)).getAllUsers();
        }
    }

    @Test
    void getAllUsersNoValidationToken() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);

            when(jwtUtil.validateToken(any())).thenReturn(false);
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Authentication required"));
            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, never()).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersNullToken() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String tokenharsh = null;
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);

            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Authentication required"));
            verify(jwtUtil, never()).validateToken(tokenharsh);
            verify(userService, never()).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersEmpty() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenReturn(email);

            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
            when(userService.findByEmail(email)).thenReturn(Optional.empty());
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Admin privileges required"));
            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersNotAdminUser() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenReturn(email);

            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
            when(userService.findByEmail(email)).thenReturn(Optional.of(user2));
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Admin privileges required"));
            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, never()).getAllUsers();
        }
    }

    @Test
    void getAllUsersException() throws Exception {
        try (MockedStatic<JwtTokenUtil> mockedStatic = Mockito.mockStatic(JwtTokenUtil.class)) {
            List<User> testList = new ArrayList<>();
            testList.add(user);
            testList.add(user2);
            String tokenharsh = "tokenharsh";
            String email = "harshm1624@gmail.com";
            mockedStatic.when(() -> JwtTokenUtil.extractToken(Mockito.any()))
                    .thenReturn(tokenharsh);
            mockedStatic.when(() -> JwtTokenUtil.extractEmail(Mockito.anyString()))
                    .thenReturn(email);

            when(jwtUtil.validateToken(tokenharsh)).thenReturn(true);
            when(userService.findByEmail(email)).thenReturn(Optional.of(user));
            Mockito.doThrow(new NoSuchElementException()).when(userService).getAllUsers();
            mockMvc.perform(get("/api/users")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value( "Get all users failed: null"));
            verify(jwtUtil, times(1)).validateToken(tokenharsh);
            verify(userService, times(1)).findByEmail(email);
            verify(userService, times(1)).getAllUsers();
        }
    }

    @Test
    void checkEmailUniquenessEmailExistence() throws Exception {
        String email = "harshmishra@gmail.com";
        when(userService.existsByEmail(email)).thenReturn(false);
        mockMvc.perform(post("/api/users/check-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isUnique").value(true));
    }
    @Test
    void checkEmailUniquenessEmailNotExistence() throws Exception {
        String email = "harshmishra@gmail.com";
        when(userService.existsByEmail(email)).thenReturn(true);
        mockMvc.perform(post("/api/users/check-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isUnique").value(false));
    }
}