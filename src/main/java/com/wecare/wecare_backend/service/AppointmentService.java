
package com.wecare.wecare_backend.service;

import com.wecare.wecare_backend.entity.Appointment;
import com.wecare.wecare_backend.repository.AppointmentRepository;
import com.wecare.wecare_backend.repository.DoctorRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    // Book appointment with validation
    public Appointment bookAppointment(Appointment appointment) {

        if (appointment.getDoctor() == null ||
            appointment.getDoctor().getId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor ID is required"
            );
        }

        Long doctorId = appointment.getDoctor().getId();

        // Check whether doctor exists
        if (!doctorRepository.existsById(doctorId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Doctor not found with ID: " + doctorId
            );
        }

        boolean alreadyBooked =
                appointmentRepository
                .existsByDoctor_IdAndAppointmentDateAndAppointmentTimeAndStatus(
                        doctorId,
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime(),
                        "CONFIRMED"
                );

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This doctor already has an appointment at this date and time"
            );
        }

        appointment.setStatus("CONFIRMED");

        return appointmentRepository.save(appointment);
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Get appointments by email
    public List<Appointment> getAppointmentsByEmail(String email) {
        return appointmentRepository.findByEmail(email);
    }

    // Cancel appointment
    public Appointment cancelAppointment(Long id) {

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Appointment not found"
                        ));

        if ("CANCELLED".equals(appointment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment is already cancelled"
            );
        }

        appointment.setStatus("CANCELLED");

        return appointmentRepository.save(appointment);
    }
}
