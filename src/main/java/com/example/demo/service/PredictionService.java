package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.model.Attendance;
import com.example.demo.model.Marks;
import com.example.demo.model.Prediction;
import com.example.demo.model.Subject;
import com.example.demo.model.User;
import com.example.demo.repository.AttendanceRepository;
import com.example.demo.repository.MarksRepository;
import com.example.demo.repository.PredictionRepository;

@Service
public class PredictionService {

    private final PredictionRepository predictionRepository;
    private final MarksRepository marksRepository;
    private final AttendanceRepository attendanceRepository;

    public PredictionService(PredictionRepository predictionRepository,
                             MarksRepository marksRepository,
                             AttendanceRepository attendanceRepository) {
        this.predictionRepository = predictionRepository;
        this.marksRepository = marksRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public void generatePrediction(User student, Subject subject) {

        List<Marks> marksList = marksRepository.findByStudentAndSubject(student, subject);

        if (marksList.isEmpty()) {
            return;
        }

        double totalMarks = 0;

        for (Marks marks : marksList) {
            totalMarks += marks.getScore();
        }

        double averageMarks = totalMarks / marksList.size();

        double attendancePercentage = 0;

        Attendance attendance = attendanceRepository
                .findByStudentAndSubject(student, subject)
                .orElse(null);

        if (attendance != null && attendance.getTotalClasses() > 0) {
            attendancePercentage =
                    (attendance.getAttendedClasses() * 100.0)
                    / attendance.getTotalClasses();
        }

        double predictedScore =
                (averageMarks * 0.7)
                + (attendancePercentage * 0.3);

        String riskLevel;

        if (predictedScore < 40) {
            riskLevel = "HIGH RISK";
        } else if (predictedScore <= 70) {
            riskLevel = "MEDIUM";
        } else {
            riskLevel = "LOW";
        }

        Prediction prediction = predictionRepository
                .findByStudentAndSubject(student, subject)
                .orElse(new Prediction());

        prediction.setStudent(student);
        prediction.setSubject(subject);
        prediction.setPredictedScore(predictedScore);
        prediction.setRiskLevel(riskLevel);

        predictionRepository.save(prediction);
    }

    public List<Prediction> getStudentPredictions(User student) {
        return predictionRepository.findByStudent(student);
    }

    public List<Prediction> getAllPredictions() {
        return predictionRepository.findAll();
    }
}