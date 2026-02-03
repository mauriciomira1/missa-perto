package com.missaperto.audit;

import java.time.Instant;
import java.util.UUID;

public class ScheduleAuditResponse {
  private UUID id;
  private UUID scheduleId;
  private UUID parishId;
  private ScheduleAuditAction action;
  private String beforeJson;
  private String afterJson;
  private UUID actorUserId;
  private Instant createdAt;

  public ScheduleAuditResponse(
      UUID id,
      UUID scheduleId,
      UUID parishId,
      ScheduleAuditAction action,
      String beforeJson,
      String afterJson,
      UUID actorUserId,
      Instant createdAt) {
    this.id = id;
    this.scheduleId = scheduleId;
    this.parishId = parishId;
    this.action = action;
    this.beforeJson = beforeJson;
    this.afterJson = afterJson;
    this.actorUserId = actorUserId;
    this.createdAt = createdAt;
  }

  public UUID getId() {
    return id;
  }

  public UUID getScheduleId() {
    return scheduleId;
  }

  public UUID getParishId() {
    return parishId;
  }

  public ScheduleAuditAction getAction() {
    return action;
  }

  public String getBeforeJson() {
    return beforeJson;
  }

  public String getAfterJson() {
    return afterJson;
  }

  public UUID getActorUserId() {
    return actorUserId;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
