package com.missaperto.schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class ScheduleResponse {
  private UUID id;
  private ScheduleType type;
  private Integer weekday;
  private LocalDate date;
  private LocalTime startTime;
  private LocalTime endTime;
  private String note;
  private boolean active;

  public ScheduleResponse(
      UUID id,
      ScheduleType type,
      Integer weekday,
      LocalDate date,
      LocalTime startTime,
      LocalTime endTime,
      String note,
      boolean active) {
    this.id = id;
    this.type = type;
    this.weekday = weekday;
    this.date = date;
    this.startTime = startTime;
    this.endTime = endTime;
    this.note = note;
    this.active = active;
  }

  public UUID getId() {
    return id;
  }

  public ScheduleType getType() {
    return type;
  }

  public Integer getWeekday() {
    return weekday;
  }

  public LocalDate getDate() {
    return date;
  }

  public LocalTime getStartTime() {
    return startTime;
  }

  public LocalTime getEndTime() {
    return endTime;
  }

  public String getNote() {
    return note;
  }

  public boolean isActive() {
    return active;
  }
}
