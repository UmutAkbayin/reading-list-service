package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.entity.User;
import dev.akbayin.readinglistapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void createUser(String username, String password) {
        userRepository.save(User.builder()
            .username(username)
            .password(passwordEncoder.encode(password))
            .build());
    }
}
