package com.missaperto.integration.osm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/osm/parishes")
@Validated
public class OsmController {

  private final OsmService osmService;

  public OsmController(OsmService osmService) {
    this.osmService = osmService;
  }

  @GetMapping("/search")
  public List<ParishCandidate> search(
      @RequestParam @NotBlank String city,
      @RequestParam @NotBlank @Size(min = 2, max = 2) String state) {
    return osmService.searchByCity(city, state);
  }

  @GetMapping("/nearby")
  public List<ParishCandidate> nearby(
      @RequestParam @NotNull Double lat,
      @RequestParam @NotNull Double lng,
      @RequestParam @Positive Integer radius) {
    return osmService.searchNearby(lat, lng, radius);
  }
}
