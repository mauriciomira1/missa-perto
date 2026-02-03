package com.missaperto.parish;

import com.missaperto.auth.SecurityUtils;
import jakarta.validation.Valid;
import com.missaperto.schedule.ScheduleResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/parishes")
public class ParishController {

  private final ParishService parishService;

  public ParishController(ParishService parishService) {
    this.parishService = parishService;
  }

  @GetMapping
  public Page<ParishSummaryResponse> list(
      @RequestParam(required = false) String city,
      @RequestParam(required = false) String state,
      @PageableDefault(size = 20) Pageable pageable) {
    return parishService.listParishes(city, state, pageable);
  }

  @GetMapping("/{id}")
  public ParishDetailResponse detail(@PathVariable UUID id) {
    return parishService.getParishDetail(id);
  }

  @GetMapping("/{id}/schedules")
  public List<ScheduleResponse> schedules(@PathVariable UUID id) {
    return parishService.listSchedules(id);
  }

  @PostMapping("/claim")
  @PreAuthorize("hasAnyRole('ADMIN','PARISH_ADMIN')")
  @ResponseStatus(HttpStatus.CREATED)
  public ParishSummaryResponse claim(
      @Valid @RequestBody ParishClaimRequest request, Authentication authentication) {
    return parishService.claim(request, SecurityUtils.getUserId(authentication));
  }

  @PutMapping("/{id}")
  @PreAuthorize("@parishSecurity.canManageParish(#id, authentication)")
  public ParishSummaryResponse update(
      @PathVariable UUID id, @Valid @RequestBody ParishUpdateRequest request) {
    return parishService.update(id, request);
  }

  @PatchMapping("/{id}/archive")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void archive(@PathVariable UUID id) {
    parishService.archive(id);
  }

  @PatchMapping("/{id}/assign-owner")
  @PreAuthorize("hasRole('ADMIN')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void assignOwner(@PathVariable UUID id, @Valid @RequestBody AssignOwnerRequest request) {
    parishService.assignOwner(id, request.getUserId());
  }
}
