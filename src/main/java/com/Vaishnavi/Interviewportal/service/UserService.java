package com.Vaishnavi.Interviewportal.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.Vaishnavi.Interviewportal.entity.User;
import com.Vaishnavi.Interviewportal.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User saveUser(User user) {
        return userRepository.save(user);
    }

public User login(String email) {
    return
    userRepository.findByEmail(email).orElse(null);
}

public List<User> getAllUsers() {
    return userRepository.findAll();
}

public void deleteUser(Long id) {
    userRepository.deleteById(id);
}

public User getUserById(Long id) {
    return userRepository.findById(id).orElse(null);
}

}