package com.missaperto.integration.osm;

import com.missaperto.common.exception.BadRequestException;
import com.missaperto.common.exception.NotFoundException;
import com.missaperto.config.CacheConfig;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.util.retry.Retry;

@Service
public class OsmService {

  private final WebClient nominatimClient;
  private final WebClient overpassClient;
  private final long retryMax;

  public OsmService(
      @Qualifier("nominatimWebClient") WebClient nominatimClient,
      @Qualifier("overpassWebClient") WebClient overpassClient,
      @Value("${app.osm.retry-max}") long retryMax) {
    this.nominatimClient = nominatimClient;
    this.overpassClient = overpassClient;
    this.retryMax = retryMax;
  }

  @Cacheable(cacheNames = CacheConfig.NOMINATIM_CACHE, key = "#city + ':' + #state")
  public List<ParishCandidate> searchByCity(String city, String state) {
    if (!StringUtils.hasText(city) || !StringUtils.hasText(state)) {
      throw new BadRequestException("Cidade e UF são obrigatórios");
    }

    String query = String.format("%s, %s, Brasil", city, state);
    var nominatimCall =
        nominatimClient
            .get()
            .uri(
                uriBuilder ->
                    uriBuilder
                        .path("/search")
                        .queryParam("format", "jsonv2")
                        .queryParam("limit", 1)
                        .queryParam("q", query)
                        .build())
            .retrieve()
            .bodyToFlux(NominatimSearchResult.class)
            .collectList();
    List<NominatimSearchResult> results = applyRetry(nominatimCall).block();

    if (results == null || results.isEmpty()) {
      throw new NotFoundException("Cidade não encontrada no Nominatim");
    }

    NominatimSearchResult result = results.get(0);
    List<String> bbox = result.getBoundingbox();
    if (bbox == null || bbox.size() < 4) {
      throw new NotFoundException("Bounding box não encontrada");
    }

    double south = Double.parseDouble(bbox.get(0));
    double north = Double.parseDouble(bbox.get(1));
    double west = Double.parseDouble(bbox.get(2));
    double east = Double.parseDouble(bbox.get(3));

    return queryOverpassByBbox(south, west, north, east);
  }

  @Cacheable(cacheNames = CacheConfig.OVERPASS_CACHE, key = "#lat + ':' + #lng + ':' + #radiusMeters")
  public List<ParishCandidate> searchNearby(double lat, double lng, int radiusMeters) {
    if (radiusMeters <= 0) {
      throw new BadRequestException("Radius deve ser positivo");
    }
    return queryOverpassByAround(lat, lng, radiusMeters);
  }

  private List<ParishCandidate> queryOverpassByBbox(
      double south, double west, double north, double east) {
    String bbox = String.format(Locale.US, "%f,%f,%f,%f", south, west, north, east);
    String query =
        "[out:json][timeout:25];(" +
            "node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"christian\"](" + bbox + ");" +
            "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"christian\"](" + bbox + ");" +
            "relation[\"amenity\"=\"place_of_worship\"][\"religion\"=\"christian\"](" + bbox + ");" +
            ");out center tags;";
    return executeOverpass(query);
  }

  private List<ParishCandidate> queryOverpassByAround(double lat, double lng, int radiusMeters) {
    String around = String.format(Locale.US, "%d,%f,%f", radiusMeters, lat, lng);
    String query =
        "[out:json][timeout:25];(" +
            "node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"christian\"](around:" + around + ");" +
            "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"christian\"](around:" + around + ");" +
            "relation[\"amenity\"=\"place_of_worship\"][\"religion\"=\"christian\"](around:" + around + ");" +
            ");out center tags;";
    return executeOverpass(query);
  }

  private List<ParishCandidate> executeOverpass(String query) {
    var overpassCall =
        overpassClient
            .post()
            .uri("/api/interpreter")
            .bodyValue(query)
            .retrieve()
            .bodyToMono(OverpassResponse.class);
    OverpassResponse response = applyRetry(overpassCall).block();

    if (response == null || response.getElements() == null) {
      return List.of();
    }

    return response.getElements().stream()
        .map(this::toCandidate)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
  }

  private ParishCandidate toCandidate(OverpassElement element) {
    Map<String, String> tags = element.getTags();
    if (tags == null || !tags.containsKey("name")) {
      return null;
    }

    if (!isCatholic(tags)) {
      return null;
    }

    double lat = extractLat(element);
    double lon = extractLon(element);
    String address = buildAddress(tags);

    return new ParishCandidate(
        tags.get("name"),
        address,
        lat,
        lon,
        element.getType(),
        element.getId(),
        firstNonBlank(tags.get("phone"), tags.get("contact:phone")),
        firstNonBlank(tags.get("website"), tags.get("contact:website")));
  }

  private boolean isCatholic(Map<String, String> tags) {
    String denomination = tags.get("denomination");
    if (denomination != null && denomination.equalsIgnoreCase("catholic")) {
      return true;
    }
    if (denomination != null && denomination.toLowerCase(Locale.ROOT).contains("catholic")) {
      return true;
    }
    String name = tags.get("name");
    if (denomination == null && name != null) {
      String lower = name.toLowerCase(Locale.ROOT);
      return lower.contains("parish") || lower.contains("paróquia") || lower.contains("paroquia");
    }
    return false;
  }

  private double extractLat(OverpassElement element) {
    if (element.getLat() != null) {
      return element.getLat();
    }
    if (element.getCenter() != null) {
      return element.getCenter().getLat();
    }
    return 0.0;
  }

  private double extractLon(OverpassElement element) {
    if (element.getLon() != null) {
      return element.getLon();
    }
    if (element.getCenter() != null) {
      return element.getCenter().getLon();
    }
    return 0.0;
  }

  private String buildAddress(Map<String, String> tags) {
    List<String> parts = new ArrayList<>();
    addIfPresent(parts, tags.get("addr:street"));
    addIfPresent(parts, tags.get("addr:housenumber"));
    addIfPresent(parts, tags.get("addr:suburb"));
    addIfPresent(parts, tags.get("addr:city"));
    addIfPresent(parts, tags.get("addr:state"));
    return String.join(", ", parts);
  }

  private void addIfPresent(List<String> parts, String value) {
    if (StringUtils.hasText(value)) {
      parts.add(value);
    }
  }

  private String firstNonBlank(String value, String fallback) {
    if (StringUtils.hasText(value)) {
      return value;
    }
    return StringUtils.hasText(fallback) ? fallback : null;
  }

  private <T> reactor.core.publisher.Mono<T> applyRetry(reactor.core.publisher.Mono<T> mono) {
    if (retryMax <= 0) {
      return mono;
    }
    return mono.retryWhen(Retry.fixedDelay(retryMax, Duration.ofMillis(200)));
  }
}
