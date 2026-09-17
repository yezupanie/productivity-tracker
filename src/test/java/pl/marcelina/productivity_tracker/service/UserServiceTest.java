package pl.marcelina.productivity_tracker.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.marcelina.productivity_tracker.dto.auth.RegisterRequestDto;
import pl.marcelina.productivity_tracker.dto.auth.UserResponseDto;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.exception.InvalidRequestException;
import pl.marcelina.productivity_tracker.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_shouldCreateUser_whenUsernameIsAvailable() {
        RegisterRequestDto requestDto = new RegisterRequestDto("marcelina", "haslo1234");

        when(userRepository.existsByUsername("marcelina")).thenReturn(false);
        when(passwordEncoder.encode("haslo1234")).thenReturn("zahaszowaneHaslo");

        User savedUser = new User();
        savedUser.setUsername("marcelina");
        savedUser.setPassword("zahaszowaneHaslo");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponseDto result = userService.register(requestDto);

        assertThat(result.username()).isEqualTo("marcelina");
    }

    @Test
    void register_shouldThrowException_whenUsernameAlreadyExists() {
        RegisterRequestDto requestDto = new RegisterRequestDto("marcelina", "haslo1234");

        when(userRepository.existsByUsername("marcelina")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(requestDto))
                .isInstanceOf(InvalidRequestException.class);

        verify(userRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
    }
}