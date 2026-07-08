package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.StudentProfile;
import com.example.demo.model.User;
import com.example.demo.repository.StudentProfileRepository;
import com.example.demo.repository.UserRepository;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    public StudentController(UserRepository userRepository, StudentProfileRepository studentProfileRepository) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public List<User> getAllStudents() {
        return userRepository.findByRole("ROLE_STUDENT");
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getStudentById(@PathVariable Long id) {

        User user = userRepository.findById(id).orElse(null);
        StudentProfile profile = null;

        if (user != null) {
            profile = studentProfileRepository.findByUser(user).orElse(null);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("profile", profile);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/profile")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<StudentProfile> createStudentProfile(
            @PathVariable Long id,
            @RequestBody StudentProfile profile) {

        User user = userRepository.findById(id).orElse(null);

        profile.setUser(user);

        StudentProfile savedProfile = studentProfileRepository.save(profile);

        return ResponseEntity.ok(savedProfile);
    }
}