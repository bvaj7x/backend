package com.example.authapi.service;

import com.example.authapi.user.UserEntity;
import com.example.authapi.user.UserRepository;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
public class UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public UserEntity register(String email, String rawPassword) {
    if (userRepository.existsByEmailIgnoreCase(email)) {
      throw new ResponseStatusException(BAD_REQUEST, "Email already exists");
    }

    UserEntity user =
        new UserEntity(UUID.randomUUID(), email.trim().toLowerCase(), passwordEncoder.encode(rawPassword));
    return userRepository.save(user);
  }

  public UserEntity login(String email, String rawPassword) {
    UserEntity user =
        userRepository
            .findByEmailIgnoreCase(email.trim())
            .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Invalid credentials"));

    if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
      throw new ResponseStatusException(UNAUTHORIZED, "Invalid credentials");
    }
    return user;
  }

  public UserEntity findByEmail(String email) {
    return userRepository
        .findByEmailIgnoreCase(email)
        .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "User not found"));
  }
}
