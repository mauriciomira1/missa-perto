package com.missaperto.auth;

import java.util.UUID;
import org.springframework.security.core.Authentication;

public final class SecurityUtils {
  private SecurityUtils() {}

  public static UUID getUserId(Authentication authentication) {
    if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
      return null;
    }
    return principal.getId();
  }
}
