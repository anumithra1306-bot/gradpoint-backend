package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Attendance;
import com.example.demo.repository.AttendanceRepository;
import com.example.demo.service.PredictionService;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final PredictionService predictionService;

    public AttendanceController(AttendanceRepository attendanceRepository, PredictionService predictionService) {
        this.attendanceRepository = attendanceRepository;
        this.predictionService = predictionService;
    }

    @GetMapping
    public ResponseEntity<List<Attendance>> getAllAttendance() {
        return ResponseEntity.ok(attendanceRepository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<Attendance> addAttendance(@RequestBody Attendance attendance) {

        Attendance savedAttendance = attendanceRepository.save(attendance);

        predictionService.generatePrediction(
                savedAttendance.getStudent(),
                savedAttendance.getSubject());

        return ResponseEntity.ok(savedAttendance);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteAttendance(@PathVariable Long id) {

        attendanceRepository.deleteById(id);

        return ResponseEntity.ok("Attendance deleted successfully.");
    }
}