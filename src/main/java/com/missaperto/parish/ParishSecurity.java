package com.missaperto.parish;

import com.missaperto.auth.UserPrincipal;
import com.missaperto.schedule.ScheduleRepository;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("parishSecurity")
public class ParishSecurity {

  private final ParishRepository parishRepository;
  private final ScheduleRepository scheduleRepository;

  public ParishSecurity(ParishRepository parishRepository, ScheduleRepository scheduleRepository) {
    this.parishRepository = parishRepository;
    this.scheduleRepository = scheduleRepository;
  }

  public boolean canManageParish(UUID parishId, Authentication authentication) {
    if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
      return false;
    }
    if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
      return true;
    }
    return parishRepository
        .findById(parishId)
        .map(parish -> principal.getId().equals(parish.getClaimedByUserId()))
        .orElse(false);
  }

  public boolean canManageSchedule(UUID scheduleId, Authentication authentication) {
    if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
      return false;
    }
    if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
      return true;
    }
    return scheduleRepository
        .findById(scheduleId)
        .map(schedule -> principal.getId().equals(schedule.getParish().getClaimedByUserId()))
        .orElse(false);
  }
}
