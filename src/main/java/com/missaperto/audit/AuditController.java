package com.missaperto.audit;

import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/audit")
public class AuditController {

  private final ScheduleAuditService auditService;

  public AuditController(ScheduleAuditService auditService) {
    this.auditService = auditService;
  }

  @GetMapping("/schedules")
  @PreAuthorize("@parishSecurity.canManageParish(#parishId, authentication)")
  public List<ScheduleAuditResponse> list(@RequestParam UUID parishId) {
    return auditService.listByParish(parishId);
  }
}
