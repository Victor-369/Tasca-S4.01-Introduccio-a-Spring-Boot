package cat.itacademy.s04.t01.userapi.services;

import cat.itacademy.s04.t01.userapi.exceptions.EmailAlreadyExistsException;
import cat.itacademy.s04.t01.userapi.models.User;
import cat.itacademy.s04.t01.userapi.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserServiceImpl userService;
    @Captor
    private ArgumentCaptor<User> userCaptor;

    @Test
    void createUser_whenEmailAlreadyExists_throwsEmailAlreadyExistsException() {
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.createUser("John", "john@example.com"));

        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_whenEmailIsNew_savesUserWithGeneratedId() {
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User created = userService.createUser("John", "john@example.com");

        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertAll(
                () -> assertNotNull(saved.id()),
                () -> assertEquals("John", saved.name()),
                () -> assertEquals("john@example.com", saved.email()),
                () -> assertEquals(saved, created));
    }
}
