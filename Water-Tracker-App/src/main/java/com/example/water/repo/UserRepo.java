package com.example.water.repo;

import com.example.water.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<UserModel,Integer> {

    Optional<UserModel> findByEmail(String email);

    boolean existsByEmail(String email);
}
