
package com.hospital.backend.service;

import com.hospital.backend.entity.Appointment;
import com.hospital.backend.repository.AppointmentRepository;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.DoctorRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    // Validate patient and doctor
    private void validatePatientAndDoctor(Appointment appointment) {

        if (appointment.getPatient() == null ||
                appointment.getPatient().getPatientId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Patient is required"
            );
        }

        if (appointment.getDoctor() == null ||
                appointment.getDoctor().getDoctorId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor is required"
            );
        }

        Long patientId = appointment.getPatient().getPatientId();
        Long doctorId = appointment.getDoctor().getDoctorId();

        if (!patientRepository.existsById(patientId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Patient not found"
            );
        }

        if (!doctorRepository.existsById(doctorId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Doctor not found"
            );
        }
    }

    // Create appointment
    public Appointment createAppointment(Appointment appointment) {

        validatePatientAndDoctor(appointment);

        if (!"CANCELLED".equalsIgnoreCase(appointment.getStatus())
                && appointmentRepository
                .existsByDoctor_DoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNot(
                        appointment.getDoctor().getDoctorId(),
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime(),
                        "CANCELLED")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Doctor already has an appointment at this date and time"
            );
        }

        return appointmentRepository.save(appointment);
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Get appointment by ID
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id).orElse(null);
    }

    // Update appointment
    public Appointment updateAppointment(Long id, Appointment appointment) {

        Appointment existingAppointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        validatePatientAndDoctor(appointment);

        if (!"CANCELLED".equalsIgnoreCase(appointment.getStatus())) {

            boolean conflict = appointmentRepository
                    .existsByDoctor_DoctorIdAndAppointmentDateAndAppointmentTimeAndStatusNotAndAppointmentIdNot(
                            appointment.getDoctor().getDoctorId(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime(),
                            "CANCELLED",
                            id
                    );

            if (conflict) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Doctor already has an appointment at this date and time"
                );
            }
        }

        existingAppointment.setPatient(appointment.getPatient());
        existingAppointment.setDoctor(appointment.getDoctor());
        existingAppointment.setAppointmentDate(appointment.getAppointmentDate());
        existingAppointment.setAppointmentTime(appointment.getAppointmentTime());
        existingAppointment.setReason(appointment.getReason());
        existingAppointment.setStatus(appointment.getStatus());

        return appointmentRepository.save(existingAppointment);
    }

    // Delete appointment
    public void deleteAppointment(Long id) {

        if (!appointmentRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Appointment not found"
            );
        }

        appointmentRepository.deleteById(id);
    }
}




