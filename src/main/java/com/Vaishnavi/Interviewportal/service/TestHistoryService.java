package com.Vaishnavi.Interviewportal.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Vaishnavi.Interviewportal.entity.TestHistory;
import com.Vaishnavi.Interviewportal.repository.TestHistoryRepository;

@Service
public class TestHistoryService {

    @Autowired
    private TestHistoryRepository repository;

    public void save(TestHistory history) {
        repository.save(history);
    }

    public List<TestHistory> getAllHistory() {
        return repository.findAll();
    }
}
