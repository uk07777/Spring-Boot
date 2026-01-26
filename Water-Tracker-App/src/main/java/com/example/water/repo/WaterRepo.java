package com.example.water.repo;

import com.example.water.model.UserModel;
import com.example.water.model.WaterModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface WaterRepo extends JpaRepository<WaterModel,Integer> {

    boolean existsByUserAndDate(UserModel user, LocalDate date);

    Page<WaterModel> findByUser(UserModel user, Pageable pageable);

    @Query("SELECT SUM(w.quantity) FROM WaterModel w " +
            "WHERE w.user = :user AND w.date BETWEEN :from AND :to")
    Long totalBetween(@Param("user") UserModel user,
                      @Param("from") LocalDate from,
                      @Param("to") LocalDate to);
}
