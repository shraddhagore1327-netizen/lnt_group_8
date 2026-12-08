
package com.hospital.backend.service;

import com.hospital.backend.entity.Appointment;
import com.hospital.backend.entity.AvailabilitySlot;
import com.hospital.backend.entity.Patient;
import com.hospital.backend.repository.AppointmentRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.AvailabilitySlotRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final AvailabilitySlotRepository slotRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            AvailabilitySlotRepository slotRepository) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.slotRepository = slotRepository;
    }

    // Validate patient
    private Patient validatePatient(Appointment appointment) {

        if (appointment.getPatient() == null ||
                appointment.getPatient().getPatientId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Patient is required"
            );
        }

        Long patientId = appointment.getPatient().getPatientId();

        return patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Patient not found"
                ));
    }

    // Get and validate availability slot
    private AvailabilitySlot getSlot(Long slotId) {

        if (slotId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Availability slot is required"
            );
        }

        return slotRepository.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Availability slot not found"
                ));
    }

    // Create appointment
    public Appointment createAppointment(Appointment appointment) {

        Patient patient = validatePatient(appointment);

        if (appointment.getAvailabilitySlot() == null ||
                appointment.getAvailabilitySlot().getSlotId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Availability slot is required"
            );
        }

        AvailabilitySlot slot = getSlot(
                appointment.getAvailabilitySlot().getSlotId()
        );

        if (!"AVAILABLE".equalsIgnoreCase(slot.getSlotStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This availability slot is already booked"
            );
        }

        appointment.setPatient(patient);
        appointment.setDoctor(slot.getDoctor());
        appointment.setAvailabilitySlot(slot);
        appointment.setAppointmentDate(slot.getSlotDate());
        appointment.setAppointmentTime(slot.getStartTime());

        if (appointment.getStatus() == null) {
            appointment.setStatus("SCHEDULED");
        }

        if ("CANCELLED".equalsIgnoreCase(appointment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot create an already cancelled appointment"
            );
        }

        slot.setSlotStatus("BOOKED");

        return appointmentRepository.save(appointment);
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Get appointment by ID
    public Appointment getAppointmentById(Long id) {

        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));
    }

    // Update or reschedule appointment
    public Appointment updateAppointment(Long id, Appointment appointment) {

        Appointment existingAppointment = getAppointmentById(id);

        Patient patient = validatePatient(appointment);

        if (appointment.getAvailabilitySlot() == null ||
                appointment.getAvailabilitySlot().getSlotId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Availability slot is required"
            );
        }

        AvailabilitySlot newSlot = getSlot(
                appointment.getAvailabilitySlot().getSlotId()
        );

        AvailabilitySlot oldSlot = existingAppointment.getAvailabilitySlot();

        boolean sameSlot = oldSlot.getSlotId()
                .equals(newSlot.getSlotId());

        String newStatus = appointment.getStatus() == null
                ? existingAppointment.getStatus()
                : appointment.getStatus();

        boolean cancelling = "CANCELLED".equalsIgnoreCase(newStatus);

        if (!cancelling) {

            boolean alreadyBooked = "BOOKED".equalsIgnoreCase(
                    newSlot.getSlotStatus()
            );

            boolean oldAppointmentActive =
                    !"CANCELLED".equalsIgnoreCase(
                            existingAppointment.getStatus()
                    );

            if (!"AVAILABLE".equalsIgnoreCase(newSlot.getSlotStatus())
                    && !(sameSlot && alreadyBooked && oldAppointmentActive)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This availability slot is already booked"
                );
            }
        }

        // Release old slot if changing slots or cancelling
        if (!sameSlot || cancelling) {
            oldSlot.setSlotStatus("AVAILABLE");
        }

        // Reserve new slot if appointment is active
        if (!cancelling) {
            newSlot.setSlotStatus("BOOKED");
        }

        existingAppointment.setPatient(patient);
        existingAppointment.setAvailabilitySlot(newSlot);
        existingAppointment.setDoctor(newSlot.getDoctor());
        existingAppointment.setAppointmentDate(newSlot.getSlotDate());
        existingAppointment.setAppointmentTime(newSlot.getStartTime());
        existingAppointment.setReason(appointment.getReason());
        existingAppointment.setStatus(newStatus);

        return appointmentRepository.save(existingAppointment);
    }

    // Delete appointment
    public void deleteAppointment(Long id) {

        Appointment appointment = getAppointmentById(id);

        AvailabilitySlot slot = appointment.getAvailabilitySlot();

        if (!"CANCELLED".equalsIgnoreCase(appointment.getStatus())) {
            slot.setSlotStatus("AVAILABLE");
        }

        appointmentRepository.delete(appointment);
    }
}
