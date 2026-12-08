
package com.hospital.backend.service;

import com.hospital.backend.entity.AvailabilitySlot;
import com.hospital.backend.entity.Doctor;
import com.hospital.backend.repository.AvailabilitySlotRepository;
import com.hospital.backend.repository.DoctorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AvailabilitySlotService {

    private final AvailabilitySlotRepository slotRepository;
    private final DoctorRepository doctorRepository;

    public AvailabilitySlotService(
            AvailabilitySlotRepository slotRepository,
            DoctorRepository doctorRepository) {
        this.slotRepository = slotRepository;
        this.doctorRepository = doctorRepository;
    }

    public List<AvailabilitySlot> getAllSlots() {
        return slotRepository.findAll();
    }

    public AvailabilitySlot getSlotById(Long id) {
        return slotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Availability slot not found"));
    }

    public AvailabilitySlot addSlot(AvailabilitySlot slot) {

        if (slot.getDoctor() == null ||
                slot.getDoctor().getDoctorId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Doctor is required");
        }

        Long doctorId = slot.getDoctor().getDoctorId();

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doctor not found"));

        if (slot.getSlotDate() == null ||
                slot.getStartTime() == null ||
                slot.getEndTime() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date, start time and end time are required");
        }

        if (slot.getSlotDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot create a slot for a past date");
        }

        if (!slot.getEndTime().isAfter(slot.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time");
        }

        boolean overlapping = slotRepository.existsOverlappingSlot(
                doctorId,
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                null
        );

        if (overlapping) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Doctor already has an overlapping slot");
        }

        slot.setDoctor(doctor);
        slot.setSlotStatus("AVAILABLE");

        return slotRepository.save(slot);
    }

    public AvailabilitySlot updateSlot(Long id, AvailabilitySlot slot) {

        AvailabilitySlot existingSlot = getSlotById(id);

        if ("BOOKED".equalsIgnoreCase(existingSlot.getSlotStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot update a booked slot");
        }

        if (slot.getDoctor() == null ||
                slot.getDoctor().getDoctorId() == null ||
                slot.getSlotDate() == null ||
                slot.getStartTime() == null ||
                slot.getEndTime() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor, date and times are required");
        }

        Long doctorId = slot.getDoctor().getDoctorId();

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doctor not found"));

        if (slot.getSlotDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot set a slot for a past date");
        }

        if (!slot.getEndTime().isAfter(slot.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time");
        }

        boolean overlapping = slotRepository.existsOverlappingSlot(
                doctorId,
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                id
        );

        if (overlapping) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Doctor already has an overlapping slot");
        }

        existingSlot.setDoctor(doctor);
        existingSlot.setSlotDate(slot.getSlotDate());
        existingSlot.setStartTime(slot.getStartTime());
        existingSlot.setEndTime(slot.getEndTime());

        return slotRepository.save(existingSlot);
    }

    public void deleteSlot(Long id) {

        AvailabilitySlot slot = getSlotById(id);

        if ("BOOKED".equalsIgnoreCase(slot.getSlotStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete a booked slot");
        }

        slotRepository.delete(slot);
    }
}
