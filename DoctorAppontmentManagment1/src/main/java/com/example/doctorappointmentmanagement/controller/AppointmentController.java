package com.example.doctorappointmentmanagement.controller;

import com.example.doctorappointmentmanagement.entity.Appointment;
import com.example.doctorappointmentmanagement.entity.Doctor;
import com.example.doctorappointmentmanagement.entity.Patient;
import com.example.doctorappointmentmanagement.service.AppointmentService;
import com.example.doctorappointmentmanagement.service.DoctorService;
import com.example.doctorappointmentmanagement.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class AppointmentController {
    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private PatientService patientService;

    @GetMapping("/appointments")
    public String listAppointments(Model model) {
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "appointments";
    }

    @GetMapping("/bookAppointment")
    public String bookForm(Model model) {
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("appointment", new Appointment());  // Command object for form binding
        return "book-appointment";
    }

    @PostMapping("/saveAppointment")
    public String saveAppointment(@ModelAttribute Appointment appointment, Model model) {
        List<Doctor> doctors = doctorService.getAllDoctors();
        List<Patient> patients = patientService.getAllPatients();
        if (doctors.isEmpty() || patients.isEmpty()) {
            model.addAttribute("error", "Add at least one doctor and one patient first!");
            model.addAttribute("doctors", doctors);
            model.addAttribute("patients", patients);
            return "book-appointment";
        }
        // Simplified: Use first doctor and patient (enhance with form selection)
        Doctor doctor = doctors.get(0);
        Patient patient = patients.get(0);
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setStatus("Scheduled");
        if (appointment.getAppointmentDateTime() == null) {
            appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(1));  // Default tomorrow
        }
        appointmentService.saveAppointment(appointment);
        return "redirect:/appointments";
    }
}