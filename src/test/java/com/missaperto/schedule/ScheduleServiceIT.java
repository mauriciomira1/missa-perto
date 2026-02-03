package com.missaperto.schedule;

import com.missaperto.common.exception.ConflictException;
import com.missaperto.config.IntegrationTestBase;
import com.missaperto.parish.Parish;
import com.missaperto.parish.ParishRepository;
import com.missaperto.parish.ParishStatus;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ScheduleServiceIT extends IntegrationTestBase {

  @Autowired private ScheduleService scheduleService;
  @Autowired private ParishRepository parishRepository;

  @Test
  void preventsDuplicateSchedule() {
    Parish parish =
        new Parish(
            UUID.randomUUID(),
            "Paróquia Teste",
            "Gama",
            "DF",
            "Rua X",
            -15.0,
            -48.0,
            "node",
            999L,
            null,
            null,
            ParishStatus.ACTIVE,
            UUID.randomUUID());
    parishRepository.save(parish);

    ScheduleRequest request = new ScheduleRequest();
    request.setType(ScheduleType.MASS);
    request.setWeekday(0);
    request.setStartTime(LocalTime.of(9, 0));

    scheduleService.createSchedule(parish.getId(), request, UUID.randomUUID());

    assertThatThrownBy(() -> scheduleService.createSchedule(parish.getId(), request, UUID.randomUUID()))
        .isInstanceOf(ConflictException.class);
  }
}
