package com.doc.docusense.service;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.UserRegistrationDTO;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.util.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @InjectMocks
    private UserService userService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private User user;
    private UserRegistrationDTO userRegistrationDTO;

    @BeforeEach
    void setup(){
        user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setVerificationToken("verification  token");
        user.setId((long) 123);
        userRegistrationDTO = new UserRegistrationDTO(user.getFirstName(), user.getSurname(), user.getEmail(), "UserHarsh@123", "UserHarsh@123", user.getPhoneNumber(), user.getOfficeLocation(), user.getCompanyRole(), user.getDept());
    }

    @Test
    void getAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(user));
        assertEquals(List.of(user), userService.getAllUsers());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void registerNewUser() {
        try (MockedStatic<JwtTokenUtil> jwtTokenUtilMock = mockStatic(JwtTokenUtil.class)) {
            when(passwordEncoder.encode(userRegistrationDTO.getPassword())).thenReturn("hashpassword@123");
            when(userRepository.save(any())).thenReturn(user);
            doNothing().when(userRepository).flush();
            jwtTokenUtilMock.when(() -> JwtTokenUtil.generateToken(Mockito.anyString())).thenReturn("verification  token");

            assertTrue(equals(user, userService.registerNewUser(userRegistrationDTO)));

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userRepository).save(captor.capture());

            User captured = captor.getValue();
            assertTrue(equals(captured, user));
            verify(passwordEncoder, times(1)).encode(userRegistrationDTO.getPassword());
            verify(userRepository, times(1)).save(any());
            verify(userRepository, times(1)).flush();
        }
    }

    @Test
    void registerNewUserNoDepart() {
        userRegistrationDTO.setDept(null);
        assertThrows(IllegalArgumentException.class, () -> {
            userService.registerNewUser(userRegistrationDTO);
                });
        verify(passwordEncoder, never()).encode(userRegistrationDTO.getPassword());
        verify(userRepository, never()).save(any());
        verify(userRepository, never()).flush();
    }

    private static boolean equals(User user1, User user2) {
        if (user1 == user2) return true;
        return  user1.isAdmin() == user2.isAdmin() && user1.isVerified() == user2.isVerified() && user1.isActive() == user2.isActive()
                && Objects.equals(user1.getId(), user2.getId()) && Objects.equals(user1.getEmail(), user2.getEmail()) && Objects.equals(user1.getFirstName(), user2.getFirstName())
                && Objects.equals(user1.getSurname(), user2.getSurname()) && Objects.equals(user1.getPhoneNumber(), user2.getPhoneNumber())
                && Objects.equals(user1.getOfficeLocation(), user2.getOfficeLocation()) && user1.getDept() == user2.getDept()
                && Objects.equals(user1.getCompanyRole(), user2.getCompanyRole()) && Objects.equals(user1.getHashPassword(), user2.getHashPassword())
                && Objects.equals(user1.getVerificationToken(), user2.getVerificationToken());
    }

    @Test
    void loadUserByUsername() {
    }

    @Test
    void getUserByEmail() {
    }

    @Test
    void authenticate() {
    }

    @Test
    void getUsersByDept() {
    }

    @Test
    void getUsersByOffice() {
    }

    @Test
    void getUsersByCompanyRole() {
    }

    @Test
    void getUserById() {
    }

    @Test
    void validate() {
    }

    @Test
    void existsById() {
    }

    @Test
    void deleteByEmail() {
    }

    @Test
    void saveUser() {
    }

    @Test
    void findByEmail() {
    }

    @Test
    void existsByEmail() {
    }
}