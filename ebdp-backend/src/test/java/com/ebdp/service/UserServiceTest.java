package com.ebdp.service;

import com.ebdp.dto.RegisterRequest;
import com.ebdp.model.Role;
import com.ebdp.model.User;
import com.ebdp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;
    UserService service;

    @BeforeEach
    void setUp(){service=new UserService(users,encoder);}

    @Test
    void technicianCanRegisterButStartsUnverified(){
        when(users.existsByUsername("tech-user")).thenReturn(false);
        when(users.existsByEmail("tech@example.test")).thenReturn(false);
        when(encoder.encode("safe-password")).thenReturn("bcrypt-hash");
        when(users.save(any(User.class))).thenAnswer(inv->inv.getArgument(0));

        User created=service.registerUser(new RegisterRequest("tech-user","tech@example.test","safe-password",Role.TECHNICIAN));

        assertEquals(Role.TECHNICIAN,created.getRole());
        assertFalse(created.isTechnicianVerified());
        assertTrue(created.isEnabled());
        assertEquals("bcrypt-hash",created.getPasswordHash());
    }

    @Test
    void publicRegistrationCannotCreateOwnerAccounts(){
        when(users.existsByUsername("old-owner")).thenReturn(false);
        when(users.existsByEmail("owner@example.test")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,()->service.registerUser(
                new RegisterRequest("old-owner","owner@example.test","safe-password",Role.OWNER)));
        verify(users,never()).save(any());
        verifyNoInteractions(encoder);
    }

    @Test
    void publicRegistrationCannotCreateAdminAccounts(){
        when(users.existsByUsername("new-admin")).thenReturn(false);
        when(users.existsByEmail("admin@example.test")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,()->service.registerUser(
                new RegisterRequest("new-admin","admin@example.test","safe-password",Role.ADMIN)));
        verify(users,never()).save(any());
        verifyNoInteractions(encoder);
    }
}
