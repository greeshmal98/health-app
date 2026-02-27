package com.example.healthapp.repository;

import com.example.healthapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, Long> {

    boolean existsByUserName(String userName);
    Optional<User> findByUserName(String userName);

}
