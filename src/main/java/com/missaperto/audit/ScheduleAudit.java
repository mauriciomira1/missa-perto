package com.missaperto.audit;

import com.missaperto.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "schedule_audit")
public class ScheduleAudit extends BaseEntity {

  @Id
  private UUID id;

  @Column(name = "schedule_id", nullable = false)
  private UUID scheduleId;

  @Column(name = "parish_id", nullable = false)
  private UUID parishId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ScheduleAuditAction action;

  @Column(name = "before_json", columnDefinition = "text")
  private String beforeJson;

  @Column(name = "after_json", columnDefinition = "text")
  private String afterJson;

  @Column(name = "actor_user_id")
  private UUID actorUserId;

  public ScheduleAudit() {}

  public ScheduleAudit(
      UUID id,
      UUID scheduleId,
      UUID parishId,
      ScheduleAuditAction action,
      String beforeJson,
      String afterJson,
      UUID actorUserId) {
    this.id = id;
    this.scheduleId = scheduleId;
    this.parishId = parishId;
    this.action = action;
    this.beforeJson = beforeJson;
    this.afterJson = afterJson;
    this.actorUserId = actorUserId;
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public UUID getScheduleId() {
    return scheduleId;
  }

  public void setScheduleId(UUID scheduleId) {
    this.scheduleId = scheduleId;
  }

  public UUID getParishId() {
    return parishId;
  }

  public void setParishId(UUID parishId) {
    this.parishId = parishId;
  }

  public ScheduleAuditAction getAction() {
    return action;
  }

  public void setAction(ScheduleAuditAction action) {
    this.action = action;
  }

  public String getBeforeJson() {
    return beforeJson;
  }

  public void setBeforeJson(String beforeJson) {
    this.beforeJson = beforeJson;
  }

  public String getAfterJson() {
    return afterJson;
  }

  public void setAfterJson(String afterJson) {
    this.afterJson = afterJson;
  }

  public UUID getActorUserId() {
    return actorUserId;
  }

  public void setActorUserId(UUID actorUserId) {
    this.actorUserId = actorUserId;
  }
}
