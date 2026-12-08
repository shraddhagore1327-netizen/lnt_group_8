
package com.hospital.backend.repository;

import com.hospital.backend.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    boolean existsByAvailabilitySlot_SlotIdAndStatus(
            Long slotId, String status);
}
