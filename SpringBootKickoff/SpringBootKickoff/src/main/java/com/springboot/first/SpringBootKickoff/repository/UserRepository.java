package com.springboot.first.SpringBootKickoff.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.springboot.first.SpringBootKickoff.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Custom finder methods if needed
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
}