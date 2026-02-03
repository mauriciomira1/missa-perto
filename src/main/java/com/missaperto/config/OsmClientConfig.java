package com.missaperto.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class OsmClientConfig {

  @Bean
  public WebClient nominatimWebClient(
      @Value("${app.osm.nominatim-base-url}") String baseUrl,
      @Value("${app.osm.user-agent}") String userAgent,
      @Value("${app.osm.timeout-ms}") long timeoutMs) {
    return baseWebClient(baseUrl, userAgent, timeoutMs);
  }

  @Bean
  public WebClient overpassWebClient(
      @Value("${app.osm.overpass-base-url}") String baseUrl,
      @Value("${app.osm.user-agent}") String userAgent,
      @Value("${app.osm.timeout-ms}") long timeoutMs) {
    return baseWebClient(baseUrl, userAgent, timeoutMs);
  }

  private WebClient baseWebClient(String baseUrl, String userAgent, long timeoutMs) {
    return WebClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader(HttpHeaders.USER_AGENT, userAgent)
        .filter(timeoutFilter(timeoutMs))
        .build();
  }

  private ExchangeFilterFunction timeoutFilter(long timeoutMs) {
    return (request, next) -> next.exchange(request).timeout(Duration.ofMillis(timeoutMs));
  }
}
