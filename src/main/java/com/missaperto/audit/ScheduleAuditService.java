package com.missaperto.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.missaperto.schedule.Schedule;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ScheduleAuditService {

  private final ScheduleAuditRepository repository;
  private final ObjectMapper objectMapper;

  public ScheduleAuditService(ScheduleAuditRepository repository, ObjectMapper objectMapper) {
    this.repository = repository;
    this.objectMapper = objectMapper;
  }

  public void logCreate(Schedule schedule, UUID actorUserId) {
    saveAudit(schedule, ScheduleAuditAction.CREATE, null, schedule, actorUserId);
  }

  public void logUpdate(Schedule before, Schedule after, UUID actorUserId) {
    saveAudit(after, ScheduleAuditAction.UPDATE, before, after, actorUserId);
  }

  public void logDelete(Schedule before, UUID actorUserId) {
    saveAudit(before, ScheduleAuditAction.DELETE, before, null, actorUserId);
  }

  public List<ScheduleAuditResponse> listByParish(UUID parishId) {
    return repository.findByParishIdOrderByCreatedAtDesc(parishId).stream()
        .map(
            audit ->
                new ScheduleAuditResponse(
                    audit.getId(),
                    audit.getScheduleId(),
                    audit.getParishId(),
                    audit.getAction(),
                    audit.getBeforeJson(),
                    audit.getAfterJson(),
                    audit.getActorUserId(),
                    audit.getCreatedAt()))
        .collect(Collectors.toList());
  }

  private void saveAudit(
      Schedule schedule,
      ScheduleAuditAction action,
      Schedule before,
      Schedule after,
      UUID actorUserId) {
    String beforeJson = toJson(before);
    String afterJson = toJson(after);
    ScheduleAudit audit =
        new ScheduleAudit(
            UUID.randomUUID(),
            schedule.getId(),
            schedule.getParish().getId(),
            action,
            beforeJson,
            afterJson,
            actorUserId);
    repository.save(audit);
  }

  private String toJson(Schedule schedule) {
    if (schedule == null) {
      return null;
    }
    try {
      ScheduleSnapshot snapshot =
          new ScheduleSnapshot(
              schedule.getId(),
              schedule.getParish().getId(),
              schedule.getType(),
              schedule.getWeekday(),
              schedule.getDate(),
              schedule.getStartTime(),
              schedule.getEndTime(),
              schedule.getNote(),
              schedule.isActive());
      return objectMapper.writeValueAsString(snapshot);
    } catch (JsonProcessingException e) {
      return "{}";
    }
  }

  private record ScheduleSnapshot(
      java.util.UUID id,
      java.util.UUID parishId,
      com.missaperto.schedule.ScheduleType type,
      Integer weekday,
      java.time.LocalDate date,
      java.time.LocalTime startTime,
      java.time.LocalTime endTime,
      String note,
      boolean active) {}
}
