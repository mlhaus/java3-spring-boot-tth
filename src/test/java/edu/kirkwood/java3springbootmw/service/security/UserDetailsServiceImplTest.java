package edu.kirkwood.java3springbootmw.service.security;

import edu.kirkwood.java3springbootmw.model.Role;
import edu.kirkwood.java3springbootmw.model.User;
import edu.kirkwood.java3springbootmw.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setEmail("auth@kirkwood.edu");
        testUser.setPassword("hashedPassword");

        Role studentRole = new Role();
        studentRole.setName("STUDENT");
        testUser.setRoles(Set.of(studentRole));
    }

    @Test
    void loadUserByUsername() {
        // --- 1. Define Mock Behavior ---
        // When findByEmail is called with the test email, return the user
        when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser)); //

        // --- 2. Call the Method Under Test ---
        UserDetails userDetails = userDetailsService.loadUserByUsername(testUser.getEmail());

        // --- 3. Verify Results ---
        assertNotNull(userDetails);
        assertEquals(testUser.getEmail(), userDetails.getUsername());
        assertEquals(testUser.getPassword(), userDetails.getPassword());

        // Check that the roles were loaded correctly (Spring adds the ROLE_ prefix internally here)
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT")));

        // --- 4. Verify Mock Interactions ---
        verify(userRepository, times(1)).findByEmail(testUser.getEmail()); //
    }
}