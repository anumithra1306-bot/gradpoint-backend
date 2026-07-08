package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.Prediction;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PredictionService;

@RestController
@RequestMapping("/api/predictions")
public class PredictionController {

    private final PredictionService predictionService;
    private final UserRepository userRepository;

    public PredictionController(PredictionService predictionService, UserRepository userRepository) {
        this.predictionService = predictionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Prediction>> getStudentPredictions(@PathVariable Long studentId) {

        User student = userRepository.findById(studentId).orElse(null);

        return ResponseEntity.ok(
                predictionService.getStudentPredictions(student));
    }

    @GetMapping
    public ResponseEntity<List<Prediction>> getAllPredictions() {

        return ResponseEntity.ok(
                predictionService.getAllPredictions());
    }
}