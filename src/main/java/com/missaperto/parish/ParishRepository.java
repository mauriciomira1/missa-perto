package com.missaperto.parish;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParishRepository extends JpaRepository<Parish, UUID> {
  Optional<Parish> findByOsmTypeAndOsmId(String osmType, long osmId);

  Page<Parish> findByCityIgnoreCaseAndStateIgnoreCaseAndStatus(
      String city, String state, ParishStatus status, Pageable pageable);

  Page<Parish> findByStatus(ParishStatus status, Pageable pageable);
}
