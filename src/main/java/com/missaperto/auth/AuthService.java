package com.missaperto.auth;

import com.missaperto.common.exception.ConflictException;
import com.missaperto.common.exception.UnauthorizedException;
import com.missaperto.user.Role;
import com.missaperto.user.User;
import com.missaperto.user.UserRepository;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final long expirationSeconds;

  public AuthService(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      @Value("${app.security.jwt.expiration-seconds}") long expirationSeconds) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.expirationSeconds = expirationSeconds;
  }

  public void register(String email, String password) {
    String normalizedEmail = email.toLowerCase();
    if (userRepository.existsByEmail(normalizedEmail)) {
      throw new ConflictException("Email já cadastrado");
    }
    User user =
        new User(UUID.randomUUID(), normalizedEmail, passwordEncoder.encode(password), Role.PARISH_ADMIN);
    userRepository.save(user);
  }

  public AuthResponse login(String email, String password) {
    User user =
        userRepository
            .findByEmail(email.toLowerCase())
            .orElseThrow(() -> new UnauthorizedException("Credenciais inválidas"));
    if (!passwordEncoder.matches(password, user.getPasswordHash())) {
      throw new UnauthorizedException("Credenciais inválidas");
    }
    String token = jwtService.generateToken(new UserPrincipal(user));
    return new AuthResponse(token, expirationSeconds);
  }
}
