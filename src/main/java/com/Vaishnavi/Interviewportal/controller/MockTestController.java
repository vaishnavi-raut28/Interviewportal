package com.Vaishnavi.Interviewportal.controller;

import com.Vaishnavi.Interviewportal.entity.MockTestAttempt;
import com.Vaishnavi.Interviewportal.entity.User;
import com.Vaishnavi.Interviewportal.service.MockTestService;
import jakarta.servlet.http.HttpSession;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MockTestController {
    private static final Set<String> TRACKS = Set.of("Java", "Spring Boot", "SQL", "Full Stack Java");
    private static final Set<String> LEVELS = Set.of("Easy", "Medium", "Hard", "Mixed");
    private static final Set<Integer> COUNTS = Set.of(10,20,30,50);
    private static final Set<Integer> TIMES = Set.of(10,20,30,60);
    private final MockTestService tests;
    public MockTestController(MockTestService tests) { this.tests = tests; }
    @GetMapping({"/mocktest", "/mock-tests"})
    public String configuration(Model model) { model.addAttribute("tracks", List.of("Java","Spring Boot","SQL","Full Stack Java")); model.addAttribute("levels", List.of("Easy","Medium","Hard","Mixed")); model.addAttribute("counts", List.of(10,20,30,50)); model.addAttribute("times", List.of(10,20,30,60)); return "mock-test-config"; }
    @PostMapping("/mock-tests/start")
    public String start(@RequestParam String track, @RequestParam String difficulty, @RequestParam int questionCount, @RequestParam int duration, HttpSession session, RedirectAttributes flash) {
        if (!TRACKS.contains(track) || !LEVELS.contains(difficulty) || !COUNTS.contains(questionCount) || !TIMES.contains(duration)) { flash.addFlashAttribute("error", "Choose a valid assessment configuration."); return "redirect:/mock-tests"; }
        User user = (User) session.getAttribute("loggedUser"); MockTestAttempt attempt = tests.create(track, difficulty, questionCount, duration, user, session.getId());
        return "redirect:/mock-tests/take/" + attempt.getId();
    }
    @GetMapping("/mock-tests/take/{id}")
    public String take(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes flash) {
        try { MockTestAttempt a = tests.get(id, session.getId()); if ("SUBMITTED".equals(a.getStatus())) return "redirect:/mock-tests/result/" + id; if (tests.isExpired(a)) { return "redirect:/mock-tests/submit/" + id + "?timedOut=true"; }
            model.addAttribute("attempt", a); model.addAttribute("questions", tests.questions(a)); model.addAttribute("deadline", a.getStartedAt().plusMinutes(a.getDurationMinutes()).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)); return "mock-test";
        } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); return "redirect:/mock-tests"; }
    }
    @PostMapping("/mock-tests/submit/{id}")
    public String submit(@PathVariable Long id, @RequestParam MultiValueMap<String,String> params, HttpSession session, RedirectAttributes flash) {
        try { Map<String,String> values = new HashMap<>(); Set<String> marked = new HashSet<>(); params.forEach((k,v) -> { if (k.startsWith("answer_") && !v.isEmpty()) values.put(k,v.get(0)); if (k.startsWith("review_") && !v.isEmpty() && "true".equals(v.get(0))) marked.add(k.substring(7)); }); tests.submit(id, session.getId(), values, marked); return "redirect:/mock-tests/result/" + id;
        } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); return "redirect:/mock-tests"; }
    }
    @GetMapping("/mock-tests/submit/{id}")
    public String timedOut(@PathVariable Long id, HttpSession session, RedirectAttributes flash) { try { tests.submit(id, session.getId(), Map.of(), Set.of()); return "redirect:/mock-tests/result/" + id; } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error", ex.getMessage()); return "redirect:/mock-tests"; } }
    @GetMapping("/mock-tests/result/{id}")
    public String result(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes flash) {
        try { MockTestAttempt a = tests.get(id, session.getId()); if (!"SUBMITTED".equals(a.getStatus())) return "redirect:/mock-tests/take/" + id; model.addAttribute("attempt",a); model.addAttribute("categoryPercentages",tests.categoryPercentages(a)); model.addAttribute("performance",tests.performance(a)); model.addAttribute("strongTopics",tests.topics(a,true)); model.addAttribute("weakTopics",tests.topics(a,false)); return "mock-test-result"; } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error",ex.getMessage()); return "redirect:/mock-tests"; }
    }
    @PostMapping("/mock-tests/retake/{id}")
    public String retake(@PathVariable Long id, HttpSession session, RedirectAttributes flash) { try { MockTestAttempt old = tests.get(id, session.getId()); MockTestAttempt next = tests.create(old.getTestTrack(),old.getDifficulty(),old.getQuestionCount(),old.getDurationMinutes(),(User)session.getAttribute("loggedUser"),session.getId()); return "redirect:/mock-tests/take/"+next.getId(); } catch (IllegalArgumentException ex) { flash.addFlashAttribute("error",ex.getMessage()); return "redirect:/mock-tests"; } }
}
