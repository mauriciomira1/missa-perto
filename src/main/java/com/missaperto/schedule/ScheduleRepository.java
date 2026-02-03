package com.missaperto.schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {

  @Query(
      "select s from Schedule s where s.parish.id = :parishId and s.active = true order by s.type, s.weekday, s.date, s.startTime")
  List<Schedule> findActiveByParishId(@Param("parishId") UUID parishId);

  @Query(
      "select s from Schedule s where s.id = :id and s.parish.id = :parishId")
  Optional<Schedule> findByIdAndParishId(@Param("id") UUID id, @Param("parishId") UUID parishId);

  @Query(
      "select count(s) > 0 from Schedule s where s.parish.id = :parishId and s.type = :type and s.weekday = :weekday and s.date is null and s.startTime = :startTime and s.active = true")
  boolean existsDuplicateWeekday(
      @Param("parishId") UUID parishId,
      @Param("type") ScheduleType type,
      @Param("weekday") Integer weekday,
      @Param("startTime") LocalTime startTime);

  @Query(
      "select count(s) > 0 from Schedule s where s.parish.id = :parishId and s.type = :type and s.date = :date and s.weekday is null and s.startTime = :startTime and s.active = true")
  boolean existsDuplicateDate(
      @Param("parishId") UUID parishId,
      @Param("type") ScheduleType type,
      @Param("date") LocalDate date,
      @Param("startTime") LocalTime startTime);
}
