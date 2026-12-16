
package com.wecare.wecare_backend.controller;
import jakarta.validation.Valid;
import com.wecare.wecare_backend.entity.Appointment;
import com.wecare.wecare_backend.entity.Doctor;
import com.wecare.wecare_backend.repository.DoctorRepository;
import com.wecare.wecare_backend.service.AppointmentService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:5173")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final DoctorRepository doctorRepository;

    public AppointmentController(
            AppointmentService appointmentService,
            DoctorRepository doctorRepository) {
        this.appointmentService = appointmentService;
        this.doctorRepository = doctorRepository;
    }

    // Book appointment
    @PostMapping
  public Appointment bookAppointment(
        @Valid @RequestBody Appointment appointment) {

        if (appointment.getDoctor() == null ||
                appointment.getDoctor().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Doctor ID is required");
        }

        Doctor doctor = doctorRepository.findById(
                appointment.getDoctor().getId()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Doctor not found"));

        appointment.setDoctor(doctor);

        return appointmentService.bookAppointment(appointment);
    }

    // Get all appointments
    @GetMapping
    public List<Appointment> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    // Get appointments by email
    @GetMapping("/user/{email}")
    public List<Appointment> getAppointmentsByEmail(
            @PathVariable String email) {
        return appointmentService.getAppointmentsByEmail(email);
    }

    // Cancel appointment
    @PutMapping("/{id}/cancel")
    public Appointment cancelAppointment(@PathVariable Long id) {
        return appointmentService.cancelAppointment(id);
    }
}
