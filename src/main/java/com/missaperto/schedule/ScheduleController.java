package com.missaperto.schedule;

import com.missaperto.auth.SecurityUtils;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ScheduleController {

  private final ScheduleService scheduleService;

  public ScheduleController(ScheduleService scheduleService) {
    this.scheduleService = scheduleService;
  }

  @PostMapping("/parishes/{parishId}/schedules")
  @PreAuthorize("@parishSecurity.canManageParish(#parishId, authentication)")
  @ResponseStatus(HttpStatus.CREATED)
  public ScheduleResponse create(
      @PathVariable UUID parishId,
      @Valid @RequestBody ScheduleRequest request,
      Authentication authentication) {
    return scheduleService.createSchedule(parishId, request, SecurityUtils.getUserId(authentication));
  }

  @PutMapping("/schedules/{scheduleId}")
  @PreAuthorize("@parishSecurity.canManageSchedule(#scheduleId, authentication)")
  public ScheduleResponse update(
      @PathVariable UUID scheduleId,
      @Valid @RequestBody ScheduleRequest request,
      Authentication authentication) {
    return scheduleService.updateSchedule(scheduleId, request, SecurityUtils.getUserId(authentication));
  }

  @DeleteMapping("/schedules/{scheduleId}")
  @PreAuthorize("@parishSecurity.canManageSchedule(#scheduleId, authentication)")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID scheduleId, Authentication authentication) {
    scheduleService.deleteSchedule(scheduleId, SecurityUtils.getUserId(authentication));
  }
}
