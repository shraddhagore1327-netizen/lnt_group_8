
package com.hospital.backend.repository;

import com.hospital.backend.entity.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface AvailabilitySlotRepository
        extends JpaRepository<AvailabilitySlot, Long> {

    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN TRUE ELSE FALSE END
        FROM AvailabilitySlot s
        WHERE s.doctor.doctorId = :doctorId
        AND s.slotDate = :slotDate
        AND s.startTime < :endTime
        AND s.endTime > :startTime
        AND (:excludeSlotId IS NULL OR s.slotId <> :excludeSlotId)
    """)
    boolean existsOverlappingSlot(
            @Param("doctorId") Long doctorId,
            @Param("slotDate") LocalDate slotDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludeSlotId") Long excludeSlotId
    );
}
