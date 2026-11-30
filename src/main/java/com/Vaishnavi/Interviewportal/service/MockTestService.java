package com.Vaishnavi.Interviewportal.service;

import com.Vaishnavi.Interviewportal.dto.AssessmentQuestion;
import com.Vaishnavi.Interviewportal.entity.*;
import com.Vaishnavi.Interviewportal.repository.MockTestAttemptRepository;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MockTestService {
    private final MockTestAttemptRepository attempts;
    private final QuestionBankService questionBank;
    public MockTestService(MockTestAttemptRepository attempts, QuestionBankService questionBank) { this.attempts = attempts; this.questionBank = questionBank; }
    public MockTestAttempt create(String track, String difficulty, int count, int duration, User user, String sessionKey) {
        MockTestAttempt a = new MockTestAttempt(); a.setTestTrack(track); a.setDifficulty(difficulty); a.setQuestionCount(count); a.setDurationMinutes(duration); a.setUser(user); a.setSessionKey(sessionKey); a.setStartedAt(LocalDateTime.now()); a.setStatus("IN_PROGRESS");
        return attempts.save(a);
    }
    public MockTestAttempt get(Long id, String sessionKey) { return attempts.findByIdAndSessionKey(id, sessionKey).orElseThrow(() -> new IllegalArgumentException("Assessment not found in this session.")); }
    public List<AssessmentQuestion> questions(MockTestAttempt attempt) { return questionBank.select(attempt.getTestTrack(), attempt.getDifficulty(), attempt.getQuestionCount(), attempt.getId()); }
    public boolean isExpired(MockTestAttempt a) { return !LocalDateTime.now().isBefore(a.getStartedAt().plusMinutes(a.getDurationMinutes())); }
    @Transactional
    public MockTestAttempt submit(Long id, String sessionKey, Map<String,String> values, Set<String> marked) {
        MockTestAttempt a = get(id, sessionKey);
        if ("SUBMITTED".equals(a.getStatus())) return a;
        List<AssessmentQuestion> qs = questions(a); int correct = 0, unanswered = 0;
        for (AssessmentQuestion q : qs) {
            String answer = values.get("answer_" + q.code()); boolean blank = answer == null || answer.isBlank(); boolean ok = !blank && q.correctAnswer().equals(answer);
            if (blank) unanswered++; if (ok) correct++;
            MockTestAnswer saved = new MockTestAnswer(); saved.setAttempt(a); saved.setQuestionCode(q.code()); saved.setCategory(q.category()); saved.setTopic(q.topic()); saved.setQuestionText(q.question()); saved.setUserAnswer(blank ? null : answer); saved.setCorrectAnswer(q.correctAnswer()); saved.setExplanation(q.explanation()); saved.setCorrect(ok); saved.setMarkedForReview(marked.contains(q.code())); a.getAnswers().add(saved);
        }
        a.setCorrectCount(correct); a.setUnansweredCount(unanswered); a.setIncorrectCount(qs.size() - correct - unanswered); a.setScore(correct); a.setPercentage(qs.isEmpty() ? 0 : (correct * 100.0 / qs.size())); a.setSubmittedAt(LocalDateTime.now());
        long elapsed = Duration.between(a.getStartedAt(), a.getSubmittedAt()).getSeconds(); a.setTimeTakenSeconds(Math.min(elapsed, a.getDurationMinutes() * 60L)); a.setStatus("SUBMITTED");
        return attempts.save(a);
    }
    public Map<String, Double> categoryPercentages(MockTestAttempt attempt) {
        return attempt.getAnswers().stream().collect(Collectors.groupingBy(MockTestAnswer::getCategory, LinkedHashMap::new, Collectors.collectingAndThen(Collectors.toList(), a -> a.stream().filter(MockTestAnswer::isCorrect).count() * 100.0 / a.size())));
    }
    public String performance(MockTestAttempt a) { double p = a.getPercentage(); return p >= 85 ? "Excellent" : p >= 70 ? "Strong" : p >= 50 ? "Developing" : "Needs practice"; }
    public List<String> topics(MockTestAttempt a, boolean strong) { return a.getAnswers().stream().collect(Collectors.groupingBy(MockTestAnswer::getTopic, Collectors.collectingAndThen(Collectors.toList(), list -> list.stream().filter(MockTestAnswer::isCorrect).count() * 100.0 / list.size()))).entrySet().stream().filter(e -> strong ? e.getValue() >= 70 : e.getValue() < 70).sorted(strong ? Map.Entry.<String,Double>comparingByValue().reversed() : Map.Entry.comparingByValue()).map(Map.Entry::getKey).limit(4).toList(); }
}
