package pl.marcelina.productivity_tracker.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import pl.marcelina.productivity_tracker.entity.User;
import pl.marcelina.productivity_tracker.exception.ResourceNotFoundException;
import pl.marcelina.productivity_tracker.repository.UserRepository;
import pl.marcelina.productivity_tracker.security.CurrentUserProvider;

@Component
public class CurrentUserProvider {

    private final UserRepository userRepository;

    public CurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono zalogowanego uzytkownika"));
    }
}