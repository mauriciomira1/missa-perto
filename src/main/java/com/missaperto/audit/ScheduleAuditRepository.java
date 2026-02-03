package com.missaperto.audit;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleAuditRepository extends JpaRepository<ScheduleAudit, UUID> {
  List<ScheduleAudit> findByParishIdOrderByCreatedAtDesc(UUID parishId);
}
