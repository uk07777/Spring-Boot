package com.example.water.service;

import com.example.water.model.UserModel;
import com.example.water.model.WaterModel;
import com.example.water.repo.UserRepo;
import com.example.water.repo.WaterRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class WaterService {

    @Autowired
    private WaterRepo waterRepo;

    @Autowired
    private UserRepo userRepo;

    // ---------------- GET LOGGED-IN USER ----------------
    private UserModel getLoggedUser() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String email = auth.getName();

        return userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ---------------- ADD INTAKE (1 PER DAY) ----------------
    public void addIntake(Long quantity) {

        UserModel user = getLoggedUser();
        LocalDate today = LocalDate.now();

        if (waterRepo.existsByUserAndDate(user, today)) {
            throw new RuntimeException("You already added today's intake");
        }

        WaterModel intake = new WaterModel();
        intake.setQuantity(quantity);
        intake.setDate(today);
        intake.setTime(LocalDateTime.now());
        intake.setUser(user);

        waterRepo.save(intake);
    }

    // ---------------- LIST WITH PAGINATION ----------------
    public Page<WaterModel> getMyIntake(int page) {

        UserModel user = getLoggedUser();

        Pageable pageable =
                PageRequest.of(page, 5, Sort.by("date").descending());

        return waterRepo.findByUser(user, pageable);
    }

    // ---------------- GET BY ID ----------------
    public WaterModel getById(Integer id) {
        return waterRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));
    }

    // ---------------- UPDATE ----------------
    public void updateIntake(Integer id, Long quantity) {

        WaterModel intake = getById(id);
        UserModel user = getLoggedUser();

        if (!intake.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        intake.setQuantity(quantity);
        waterRepo.save(intake);
    }

    // ---------------- DELETE ----------------
    public void deleteIntake(Integer id) {

        WaterModel intake = getById(id);
        UserModel user = getLoggedUser();

        if (!intake.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        waterRepo.delete(intake);
    }

    // ---------------- TOTAL BETWEEN DATES ----------------
    public Long getTotalBetween(LocalDate from, LocalDate to) {

        UserModel user = getLoggedUser();

        Long total = waterRepo.totalBetween(user, from, to);
        return total == null ? 0 : total;
    }
}
