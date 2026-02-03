package com.missaperto.config;

import com.missaperto.user.Role;
import com.missaperto.user.User;
import com.missaperto.user.UserRepository;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class AdminSeeder implements ApplicationRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final String adminEmail;
  private final String adminPassword;

  public AdminSeeder(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      @Value("${app.admin.initial-email}") String adminEmail,
      @Value("${app.admin.initial-password}") String adminPassword) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.adminEmail = adminEmail;
    this.adminPassword = adminPassword;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (!StringUtils.hasText(adminPassword)) {
      return;
    }
    if (userRepository.existsByEmail(adminEmail.toLowerCase())) {
      return;
    }
    User admin =
        new User(
            UUID.randomUUID(),
            adminEmail.toLowerCase(),
            passwordEncoder.encode(adminPassword),
            Role.ADMIN);
    userRepository.save(admin);
  }
}
