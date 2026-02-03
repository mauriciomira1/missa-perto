package com.missaperto.auth;

public class AuthResponse {
  private String token;
  private long expiresIn;

  public AuthResponse(String token, long expiresIn) {
    this.token = token;
    this.expiresIn = expiresIn;
  }

  public String getToken() {
    return token;
  }

  public long getExpiresIn() {
    return expiresIn;
  }
}
