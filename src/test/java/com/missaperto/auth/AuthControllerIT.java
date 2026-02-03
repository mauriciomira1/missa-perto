package com.missaperto.auth;

import com.missaperto.config.IntegrationTestBase;
import com.missaperto.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class AuthControllerIT extends IntegrationTestBase {

  @Autowired private MockMvc mockMvc;
  @Autowired private UserRepository userRepository;

  @Test
  void registerAndLogin() throws Exception {
    String payload = "{\"email\":\"test@paroquia.com\",\"password\":\"secret123\"}";

    mockMvc
        .perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(payload))
        .andExpect(status().isCreated());

    assertThat(userRepository.existsByEmail("test@paroquia.com")).isTrue();

    mockMvc
        .perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(payload))
        .andExpect(status().isOk());
  }
}
