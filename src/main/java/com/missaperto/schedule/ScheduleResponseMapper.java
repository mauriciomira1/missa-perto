package com.missaperto.schedule;

public final class ScheduleResponseMapper {
  private ScheduleResponseMapper() {}

  public static ScheduleResponse toResponse(Schedule schedule) {
    return new ScheduleResponse(
        schedule.getId(),
        schedule.getType(),
        schedule.getWeekday(),
        schedule.getDate(),
        schedule.getStartTime(),
        schedule.getEndTime(),
        schedule.getNote(),
        schedule.isActive());
  }
}
