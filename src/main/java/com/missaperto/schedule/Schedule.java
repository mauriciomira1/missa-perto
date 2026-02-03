package com.missaperto.schedule;

import com.missaperto.common.BaseEntity;
import com.missaperto.parish.Parish;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "schedules")
public class Schedule extends BaseEntity {

  @Id
  private UUID id;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "parish_id", nullable = false)
  private Parish parish;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ScheduleType type;

  private Integer weekday;

  private LocalDate date;

  @Column(name = "start_time", nullable = false)
  private LocalTime startTime;

  @Column(name = "end_time")
  private LocalTime endTime;

  private String note;

  @Column(nullable = false)
  private boolean active;

  public Schedule() {}

  public Schedule(
      UUID id,
      Parish parish,
      ScheduleType type,
      Integer weekday,
      LocalDate date,
      LocalTime startTime,
      LocalTime endTime,
      String note,
      boolean active) {
    this.id = id;
    this.parish = parish;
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

  public void setId(UUID id) {
    this.id = id;
  }

  public Parish getParish() {
    return parish;
  }

  public void setParish(Parish parish) {
    this.parish = parish;
  }

  public ScheduleType getType() {
    return type;
  }

  public void setType(ScheduleType type) {
    this.type = type;
  }

  public Integer getWeekday() {
    return weekday;
  }

  public void setWeekday(Integer weekday) {
    this.weekday = weekday;
  }

  public LocalDate getDate() {
    return date;
  }

  public void setDate(LocalDate date) {
    this.date = date;
  }

  public LocalTime getStartTime() {
    return startTime;
  }

  public void setStartTime(LocalTime startTime) {
    this.startTime = startTime;
  }

  public LocalTime getEndTime() {
    return endTime;
  }

  public void setEndTime(LocalTime endTime) {
    this.endTime = endTime;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
