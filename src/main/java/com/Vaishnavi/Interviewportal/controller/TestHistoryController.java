package com.Vaishnavi.Interviewportal.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.Vaishnavi.Interviewportal.service.TestHistoryService;

@Controller
public class TestHistoryController {

    @Autowired
    private TestHistoryService testHistoryService;

    @GetMapping("/results")
    public String results(Model model) {

        model.addAttribute("historyList",
                testHistoryService.getAllHistory());

        return "results";
    }
}
