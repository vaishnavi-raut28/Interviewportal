package com.Vaishnavi.Interviewportal.dto;
import java.util.List;
public record AssessmentQuestion(String code, String category, String topic, String difficulty,
                                 String question, List<String> options, String correctAnswer,
                                 String explanation) { }
