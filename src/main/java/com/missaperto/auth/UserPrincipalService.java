package com.missaperto.auth;

import com.missaperto.user.User;
import com.missaperto.user.UserRepository;
import java.util.UUID;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserPrincipalService implements UserDetailsService {

  private final UserRepository userRepository;

  public UserPrincipalService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) {
    User user =
        userRepository
            .findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return new UserPrincipal(user);
  }

  public UserDetails loadUserById(UUID id) {
    User user =
        userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User not found"));
    return new UserPrincipal(user);
  }
}
