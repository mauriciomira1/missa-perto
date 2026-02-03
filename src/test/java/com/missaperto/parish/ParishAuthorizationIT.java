package com.missaperto.parish;

import com.missaperto.auth.JwtService;
import com.missaperto.auth.UserPrincipal;
import com.missaperto.config.IntegrationTestBase;
import com.missaperto.user.Role;
import com.missaperto.user.User;
import com.missaperto.user.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class ParishAuthorizationIT extends IntegrationTestBase {

  @Autowired private MockMvc mockMvc;
  @Autowired private UserRepository userRepository;
  @Autowired private ParishRepository parishRepository;
  @Autowired private JwtService jwtService;
  @Autowired private PasswordEncoder passwordEncoder;

  @Test
  void parishAdminCannotUpdateAnotherParish() throws Exception {
    User owner =
        new User(UUID.randomUUID(), "owner@paroquia.com", passwordEncoder.encode("123"), Role.PARISH_ADMIN);
    userRepository.save(owner);
    User other =
        new User(UUID.randomUUID(), "other@paroquia.com", passwordEncoder.encode("123"), Role.PARISH_ADMIN);
    userRepository.save(other);

    Parish parish =
        new Parish(
            UUID.randomUUID(),
            "Paróquia A",
            "Gama",
            "DF",
            "Rua 1",
            -15.9,
            -48.0,
            "node",
            123L,
            null,
            null,
            ParishStatus.ACTIVE,
            owner.getId());
    parishRepository.save(parish);

    String token = jwtService.generateToken(new UserPrincipal(other));

    String payload =
        "{\"name\":\"Paróquia A\",\"city\":\"Gama\",\"state\":\"DF\",\"addressLine\":\"Rua 1\"}";

    mockMvc
        .perform(
            put("/parishes/" + parish.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
        .andExpect(status().isForbidden());
  }
}
