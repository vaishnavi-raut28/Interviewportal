package com.Vaishnavi.Interviewportal.controller;
import com.Vaishnavi.Interviewportal.service.QuestionBankService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@Controller
public class ContentController {
  private final QuestionBankService questions;
  public ContentController(QuestionBankService questions) { this.questions = questions; }
  @GetMapping("/learn") public String learn() { return "learn"; }
  @GetMapping("/practice") public String practice(@RequestParam(defaultValue="Java") String track,@RequestParam(defaultValue="Mixed") String difficulty, Model model) { model.addAttribute("track",track); model.addAttribute("difficulty",difficulty); model.addAttribute("questions",questions.practice(track,difficulty)); return "practice"; }
  @GetMapping("/resources") public String resources() { return "resources"; }
  @PostMapping("/practice/check") @ResponseBody
  public Map<String, Object> checkPracticeAnswer(@RequestParam String questionCode, @RequestParam String answer) {
    var question = questions.findByCode(questionCode).orElseThrow(() -> new IllegalArgumentException("Unknown practice question"));
    boolean correct = question.correctAnswer().equals(answer);
    return Map.of("correct", correct, "correctAnswer", question.correctAnswer(), "explanation", question.explanation());
  }
}
