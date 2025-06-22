package com.doc.docusense.service;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.Notification;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.UserRegistrationDTO;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.util.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @InjectMocks
    private UserService userService;
    @Mock
    private NotificationService notificationService;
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
        user.setVerified(true);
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
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
                User us = invocation.getArgument(0);
                us.setId(123L);
                return us;
            });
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
            verify(notificationService, times(1)).createNotification(any(Notification.class));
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
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        UserDetails userDetails = userService.loadUserByUsername(user.getEmail());
        assertEquals(user.getEmail(), userDetails.getUsername());
        assertEquals(user.getHashPassword(), userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
        verify(userRepository, times(1)).findByEmail(user.getEmail());
    }

    @Test
    void loadUserByUsernameAdmin() {
        user.setAdmin(true);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        UserDetails userDetails = userService.loadUserByUsername(user.getEmail());
        assertEquals(user.getEmail(), userDetails.getUsername());
        assertEquals(user.getHashPassword(), userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
        verify(userRepository, times(1)).findByEmail(user.getEmail());
    }

    @Test
    void loadUserByUsername2() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> {
            userService.loadUserByUsername(user.getEmail());
        });
        verify(userRepository, times(1)).findByEmail(user.getEmail());
    }

    @Test
    void findByEmail() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        assertEquals(Optional.of(user), userService.findByEmail(user.getEmail()));
        verify(userRepository, times(1)).findByEmail(user.getEmail());
    }

    @Test
    void authenticate() {
        String password = "password";
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, user.getHashPassword())).thenReturn(true);
        assertEquals(user, userService.authenticate(user.getEmail(), password));
        verify(userRepository, times(1)).findByEmail(user.getEmail());
        verify(passwordEncoder, times(1)).matches(password, user.getHashPassword());
    }

    @Test
    void nAuthenticate() {
        String password = "password";
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, user.getHashPassword())).thenReturn(false);
        assertNull(userService.authenticate(user.getEmail(), password));
        verify(userRepository, times(1)).findByEmail(user.getEmail());
        verify(passwordEncoder, times(1)).matches(password, user.getHashPassword());
    }

    @Test
    void nAuthenticate2() {
        String password = "password";
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.empty());
        assertNull(userService.authenticate(user.getEmail(), password));
        verify(userRepository, times(1)).findByEmail(user.getEmail());
        verify(passwordEncoder, never()).matches(password, user.getHashPassword());
    }

    @Test
    void getUsersByDept() {
        when(userRepository.findByDept(user.getDept())).thenReturn(List.of(user));
        assertEquals(List.of(user), userService.getUsersByDept(user.getDept()));
        verify(userRepository, times(1)).findByDept(user.getDept());
    }

    @Test
    void getUsersByOffice() {
        when(userRepository.findByOfficeLocation(user.getOfficeLocation())).thenReturn(List.of(user));
        assertEquals(List.of(user), userService.getUsersByOffice(user.getOfficeLocation()));
        verify(userRepository, times(1)).findByOfficeLocation(user.getOfficeLocation());
    }

    @Test
    void getUsersByCompanyRole() {
        when(userRepository.findByCompanyRole(user.getCompanyRole())).thenReturn(List.of(user));
        assertEquals(List.of(user), userService.getUsersByCompanyRole(user.getCompanyRole()));
        verify(userRepository, times(1)).findByCompanyRole(user.getCompanyRole());
    }

    @Test
    void getUserById() {
        when(userRepository.getUserById(user.getId())).thenReturn(Optional.of(user));
        assertEquals(Optional.of(user), userService.getUserById(user.getId()));
        verify(userRepository, times(1)).getUserById(user.getId());
    }

    @Test
    void validate() {
        user.setAdmin(true);
        when(userRepository.getUserById(user.getId())).thenReturn(Optional.of(user));
        assertTrue(userService.validate(user.getId()));
        verify(userRepository, times(1)).getUserById(user.getId());
    }

    @Test
    void validate2() {
        user.setCanMW(true);
        when(userRepository.getUserById(user.getId())).thenReturn(Optional.of(user));
        assertTrue(userService.validate(user.getId()));
        verify(userRepository, times(1)).getUserById(user.getId());
    }

    @Test
    void validate3() {
        when(userRepository.getUserById(user.getId())).thenReturn(Optional.of(user));
        assertFalse(userService.validate(user.getId()));
        verify(userRepository, times(1)).getUserById(user.getId());
    }

    @Test
    void validateNoUser() {
        user.setAdmin(true);
        when(userRepository.getUserById(user.getId())).thenReturn(Optional.empty());
        assertFalse(userService.validate(user.getId()));
        verify(userRepository, times(1)).getUserById(user.getId());
    }

    @Test
    void existsById() {
        when(userRepository.existsById(user.getId())).thenReturn(true);
        assertTrue(userService.existsById(user.getId()));
        verify(userRepository, times(1)).existsById(user.getId());
    }

    @Test
    void deleteByEmail() {
        userService.deleteByEmail(user.getEmail());
        verify(userRepository, times(1)).deleteByEmail(user.getEmail());
    }

    @Test
    void saveUser() {
        when(passwordEncoder.encode(any())).thenReturn(user.getHashPassword());
        when(userRepository.save(any())).thenReturn(user);
        userService.saveUser(userRegistrationDTO);
        verify(userRepository, times(1)).save(any());
        verify(passwordEncoder, times(1)).encode(any());
    }

    @Test
    void saveUserNull() {
        userRegistrationDTO.setPhoneNumber(null);
        userRegistrationDTO.setOfficeLocation(null);
        userRegistrationDTO.setCompanyRole(null);
        when(passwordEncoder.encode(any())).thenReturn(user.getHashPassword());
        when(userRepository.save(any())).thenReturn(user);
        userService.saveUser(userRegistrationDTO);
        verify(userRepository, times(1)).save(any());
        verify(passwordEncoder, times(1)).encode(any());
    }

    @Test
    void existsByEmail() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);
        assertTrue(userService.existsByEmail(user.getEmail()));
        verify(userRepository, times(1)).existsByEmail(user.getEmail());
    }

    @Test
    void update() {
        userService.update(user);
        verify(userRepository).save(user);
    }

    @Test
    void updateFromDTO() {
        when(userRepository.findByEmail(userRegistrationDTO.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(userRegistrationDTO.getPassword())).thenReturn(user.getHashPassword());
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User updated = userService.updateFromDTO(userRegistrationDTO);

        assertEquals(user.getFirstName(), updated.getFirstName());
        assertEquals(user.getPhoneNumber(), updated.getPhoneNumber());
        assertEquals(user.getOfficeLocation(), updated.getOfficeLocation());
        assertEquals(user.getDept(), updated.getDept());
        assertEquals(user.getCompanyRole(), updated.getCompanyRole());
        assertEquals(user.getHashPassword(), updated.getHashPassword());

        verify(userRepository).findByEmail(user.getEmail());
        verify(passwordEncoder).encode(userRegistrationDTO.getPassword());
        verify(userRepository).save(updated);
    }

    @Test
    void updateFromDTONull() {
        userRegistrationDTO.setPhoneNumber(null);
        userRegistrationDTO.setOfficeLocation(null);
        userRegistrationDTO.setCompanyRole(null);
        when(userRepository.findByEmail(userRegistrationDTO.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(userRegistrationDTO.getPassword())).thenReturn(user.getHashPassword());
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User updated = userService.updateFromDTO(userRegistrationDTO);

        assertEquals(user.getFirstName(), updated.getFirstName());
        assertNull( updated.getPhoneNumber());
        assertNull( updated.getOfficeLocation());
        assertEquals(user.getDept(), updated.getDept());
        assertNull( updated.getCompanyRole());
        assertEquals(user.getHashPassword(), updated.getHashPassword());

        verify(userRepository).findByEmail(user.getEmail());
        verify(passwordEncoder).encode(userRegistrationDTO.getPassword());
        verify(userRepository).save(updated);
    }
}