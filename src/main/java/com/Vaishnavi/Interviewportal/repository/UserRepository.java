package com.Vaishnavi.Interviewportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.Vaishnavi.Interviewportal.entity.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User>findByEmail(String email);
}

// @Repository
// public interface UserRepository extends JpaRepository<User, Long> {

//     User findByEmail(String email);

// }