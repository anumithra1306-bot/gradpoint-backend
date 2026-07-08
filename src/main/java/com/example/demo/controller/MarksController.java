package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Marks;
import com.example.demo.model.User;
import com.example.demo.repository.MarksRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PredictionService;

@RestController
@RequestMapping("/api/marks")
public class MarksController {

    private final MarksRepository marksRepository;
    private final UserRepository userRepository;
    private final PredictionService predictionService;

    public MarksController(MarksRepository marksRepository,
                           UserRepository userRepository,
                           PredictionService predictionService) {
        this.marksRepository = marksRepository;
        this.userRepository = userRepository;
        this.predictionService = predictionService;
    }

    @GetMapping
    public ResponseEntity<List<Marks>> getAllMarks() {
        return ResponseEntity.ok(marksRepository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<Marks> addMarks(@RequestBody Marks marks) {

        if (marks.getDate() == null) {
            marks.setDate(LocalDate.now());
        }

        Marks savedMarks = marksRepository.save(marks);

        predictionService.generatePrediction(
                savedMarks.getStudent(),
                savedMarks.getSubject());

        return ResponseEntity.ok(savedMarks);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Marks>> getMarksByStudent(
            @PathVariable Long studentId) {

        User student = userRepository.findById(studentId).orElse(null);

        return ResponseEntity.ok(
                marksRepository.findByStudent(student));
    }
}