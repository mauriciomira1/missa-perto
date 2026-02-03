package com.missaperto.schedule;

import com.missaperto.audit.ScheduleAuditService;
import com.missaperto.common.exception.BadRequestException;
import com.missaperto.common.exception.ConflictException;
import com.missaperto.common.exception.NotFoundException;
import com.missaperto.parish.Parish;
import com.missaperto.parish.ParishRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ScheduleService {

  private final ScheduleRepository scheduleRepository;
  private final ParishRepository parishRepository;
  private final ScheduleAuditService auditService;

  public ScheduleService(
      ScheduleRepository scheduleRepository,
      ParishRepository parishRepository,
      ScheduleAuditService auditService) {
    this.scheduleRepository = scheduleRepository;
    this.parishRepository = parishRepository;
    this.auditService = auditService;
  }

  public ScheduleResponse createSchedule(UUID parishId, ScheduleRequest request, UUID actorUserId) {
    Parish parish =
        parishRepository.findById(parishId).orElseThrow(() -> new NotFoundException("Paróquia não encontrada"));
    validateRequest(request);
    checkDuplicate(parishId, request, null);
    Schedule schedule =
        new Schedule(
            UUID.randomUUID(),
            parish,
            request.getType(),
            request.getWeekday(),
            request.getDate(),
            request.getStartTime(),
            request.getEndTime(),
            request.getNote(),
            true);
    scheduleRepository.save(schedule);
    auditService.logCreate(schedule, actorUserId);
    return ScheduleResponseMapper.toResponse(schedule);
  }

  public ScheduleResponse updateSchedule(UUID scheduleId, ScheduleRequest request, UUID actorUserId) {
    Schedule schedule =
        scheduleRepository
            .findById(scheduleId)
            .orElseThrow(() -> new NotFoundException("Horário não encontrado"));
    validateRequest(request);
    checkDuplicate(schedule.getParish().getId(), request, schedule);
    Schedule before = cloneSchedule(schedule);
    schedule.setType(request.getType());
    schedule.setWeekday(request.getWeekday());
    schedule.setDate(request.getDate());
    schedule.setStartTime(request.getStartTime());
    schedule.setEndTime(request.getEndTime());
    schedule.setNote(request.getNote());
    scheduleRepository.save(schedule);
    auditService.logUpdate(before, schedule, actorUserId);
    return ScheduleResponseMapper.toResponse(schedule);
  }

  public void deleteSchedule(UUID scheduleId, UUID actorUserId) {
    Schedule schedule =
        scheduleRepository
            .findById(scheduleId)
            .orElseThrow(() -> new NotFoundException("Horário não encontrado"));
    Schedule before = cloneSchedule(schedule);
    schedule.setActive(false);
    scheduleRepository.save(schedule);
    auditService.logDelete(before, actorUserId);
  }

  private void validateRequest(ScheduleRequest request) {
    boolean hasWeekday = request.getWeekday() != null;
    boolean hasDate = request.getDate() != null;
    if (hasWeekday == hasDate) {
      throw new BadRequestException("Informe weekday ou date (exclusivo)");
    }
    if (hasWeekday && (request.getWeekday() < 0 || request.getWeekday() > 6)) {
      throw new BadRequestException("weekday deve ser entre 0 e 6");
    }
    if (request.getEndTime() != null && request.getEndTime().isBefore(request.getStartTime())) {
      throw new BadRequestException("endTime deve ser maior ou igual a startTime");
    }
  }

  private void checkDuplicate(UUID parishId, ScheduleRequest request, Schedule current) {
    if (current != null && isSame(current, request)) {
      return;
    }
    boolean exists;
    if (request.getWeekday() != null) {
      exists =
          scheduleRepository.existsDuplicateWeekday(
              parishId, request.getType(), request.getWeekday(), request.getStartTime());
    } else {
      exists =
          scheduleRepository.existsDuplicateDate(
              parishId, request.getType(), request.getDate(), request.getStartTime());
    }
    if (exists) {
      throw new ConflictException("Horário duplicado para a paróquia");
    }
  }

  private boolean isSame(Schedule schedule, ScheduleRequest request) {
    return schedule.getType() == request.getType()
        && equalsInt(schedule.getWeekday(), request.getWeekday())
        && equalsObj(schedule.getDate(), request.getDate())
        && equalsObj(schedule.getStartTime(), request.getStartTime());
  }

  private boolean equalsInt(Integer a, Integer b) {
    return a == null ? b == null : a.equals(b);
  }

  private boolean equalsObj(Object a, Object b) {
    return a == null ? b == null : a.equals(b);
  }

  private Schedule cloneSchedule(Schedule schedule) {
    return new Schedule(
        schedule.getId(),
        schedule.getParish(),
        schedule.getType(),
        schedule.getWeekday(),
        schedule.getDate(),
        schedule.getStartTime(),
        schedule.getEndTime(),
        schedule.getNote(),
        schedule.isActive());
  }
}
