package com.missaperto.parish;

import com.missaperto.common.exception.BadRequestException;
import com.missaperto.common.exception.ConflictException;
import com.missaperto.common.exception.NotFoundException;
import com.missaperto.schedule.ScheduleRepository;
import com.missaperto.schedule.ScheduleResponse;
import com.missaperto.schedule.ScheduleResponseMapper;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ParishService {

  private final ParishRepository parishRepository;
  private final ScheduleRepository scheduleRepository;

  public ParishService(ParishRepository parishRepository, ScheduleRepository scheduleRepository) {
    this.parishRepository = parishRepository;
    this.scheduleRepository = scheduleRepository;
  }

  public Page<ParishSummaryResponse> listParishes(String city, String state, Pageable pageable) {
    Page<Parish> page;
    if (StringUtils.hasText(city) && StringUtils.hasText(state)) {
      page =
          parishRepository.findByCityIgnoreCaseAndStateIgnoreCaseAndStatus(
              city, normalizeState(state), ParishStatus.ACTIVE, pageable);
    } else {
      page = parishRepository.findByStatus(ParishStatus.ACTIVE, pageable);
    }
    return page.map(this::toSummary);
  }

  public ParishDetailResponse getParishDetail(UUID id) {
    Parish parish =
        parishRepository.findById(id).orElseThrow(() -> new NotFoundException("Paróquia não encontrada"));
    if (parish.getStatus() == ParishStatus.ARCHIVED) {
      throw new NotFoundException("Paróquia não encontrada");
    }
    List<ScheduleResponse> schedules =
        scheduleRepository.findActiveByParishId(parish.getId()).stream()
            .map(ScheduleResponseMapper::toResponse)
            .collect(Collectors.toList());
    return toDetail(parish, schedules);
  }

  public List<ScheduleResponse> listSchedules(UUID parishId) {
    Parish parish =
        parishRepository.findById(parishId).orElseThrow(() -> new NotFoundException("Paróquia não encontrada"));
    if (parish.getStatus() == ParishStatus.ARCHIVED) {
      throw new NotFoundException("Paróquia não encontrada");
    }
    return scheduleRepository.findActiveByParishId(parish.getId()).stream()
        .map(ScheduleResponseMapper::toResponse)
        .collect(Collectors.toList());
  }

  public ParishSummaryResponse claim(ParishClaimRequest request, UUID userId) {
    String osmType = normalizeOsmType(request.getOsmType());
    Parish parish = parishRepository.findByOsmTypeAndOsmId(osmType, request.getOsmId()).orElse(null);
    if (parish != null) {
      if (parish.getClaimedByUserId() != null && !parish.getClaimedByUserId().equals(userId)) {
        throw new ConflictException("Paróquia já reivindicada");
      }
      parish.setClaimedByUserId(userId);
      parishRepository.save(parish);
      return toSummary(parish);
    }

    Parish newParish =
        new Parish(
            UUID.randomUUID(),
            request.getName(),
            request.getCity(),
            normalizeState(request.getState()),
            request.getAddressLine(),
            request.getLat(),
            request.getLng(),
            osmType,
            request.getOsmId(),
            request.getPhone(),
            request.getWebsite(),
            ParishStatus.ACTIVE,
            userId);
    parishRepository.save(newParish);
    return toSummary(newParish);
  }

  public ParishSummaryResponse update(UUID parishId, ParishUpdateRequest request) {
    Parish parish =
        parishRepository.findById(parishId).orElseThrow(() -> new NotFoundException("Paróquia não encontrada"));
    parish.setName(request.getName());
    parish.setCity(request.getCity());
    parish.setState(normalizeState(request.getState()));
    parish.setAddressLine(request.getAddressLine());
    parish.setPhone(request.getPhone());
    parish.setWebsite(request.getWebsite());
    parishRepository.save(parish);
    return toSummary(parish);
  }

  public void archive(UUID parishId) {
    Parish parish =
        parishRepository.findById(parishId).orElseThrow(() -> new NotFoundException("Paróquia não encontrada"));
    parish.setStatus(ParishStatus.ARCHIVED);
    parishRepository.save(parish);
  }

  public void assignOwner(UUID parishId, UUID userId) {
    Parish parish =
        parishRepository.findById(parishId).orElseThrow(() -> new NotFoundException("Paróquia não encontrada"));
    parish.setClaimedByUserId(userId);
    parishRepository.save(parish);
  }

  private String normalizeState(String state) {
    if (!StringUtils.hasText(state) || state.length() != 2) {
      throw new BadRequestException("UF inválida");
    }
    return state.toUpperCase();
  }

  private String normalizeOsmType(String osmType) {
    if (!StringUtils.hasText(osmType)) {
      throw new BadRequestException("osmType é obrigatório");
    }
    String normalized = osmType.trim().toLowerCase();
    if (!List.of("node", "way", "relation").contains(normalized)) {
      throw new BadRequestException("osmType inválido");
    }
    return normalized;
  }

  private ParishSummaryResponse toSummary(Parish parish) {
    return new ParishSummaryResponse(
        parish.getId(),
        parish.getName(),
        parish.getCity(),
        parish.getState(),
        parish.getAddressLine(),
        parish.getLat(),
        parish.getLng(),
        parish.getPhone(),
        parish.getWebsite());
  }

  private ParishDetailResponse toDetail(Parish parish, List<ScheduleResponse> schedules) {
    return new ParishDetailResponse(
        parish.getId(),
        parish.getName(),
        parish.getCity(),
        parish.getState(),
        parish.getAddressLine(),
        parish.getLat(),
        parish.getLng(),
        parish.getPhone(),
        parish.getWebsite(),
        schedules);
  }
}
