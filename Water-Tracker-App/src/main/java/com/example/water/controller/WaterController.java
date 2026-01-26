package com.example.water.controller;

import com.example.water.model.WaterModel;
import com.example.water.service.WaterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/intake")
public class WaterController {

    @Autowired
    private WaterService waterService;

    // ---------------- ADD ----------------

    @GetMapping("/add")
    public String showAddForm() {
        return "add-intake";
    }

    @PostMapping("/add")
    public String addIntake(@RequestParam Long quantity, Model model) {

        try {
            waterService.addIntake(quantity);
            return "redirect:/intake/list";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "add-intake";
        }
    }

    // ---------------- LIST + PAGINATION ----------------

    @GetMapping("/list")
    public String listIntake(
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<WaterModel> intakePage = waterService.getMyIntake(page);

        model.addAttribute("intakes", intakePage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", intakePage.getTotalPages());

        return "intake-list";
    }

    // ---------------- EDIT ----------------

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Integer id, Model model) {

        WaterModel intake = waterService.getById(id);
        model.addAttribute("intake", intake);

        return "edit-intake";
    }

    @PostMapping("/update")
    public String updateIntake(@RequestParam Integer id,
                               @RequestParam Long quantity) {

        waterService.updateIntake(id, quantity);
        return "redirect:/intake/list";
    }

    // ---------------- DELETE ----------------

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {

        waterService.deleteIntake(id);
        return "redirect:/intake/list";
    }

    // ---------------- DIFFERENCE BETWEEN DATES ----------------

    @GetMapping("/diff")
    public String diffPage() {
        return "date-diff";
    }

    @PostMapping("/diff")
    public String diffResult(@RequestParam LocalDate from,
                             @RequestParam LocalDate to,
                             Model model) {

        Long total = waterService.getTotalBetween(from, to);

        model.addAttribute("total", total);
        model.addAttribute("from", from);
        model.addAttribute("to", to);

        return "date-diff";
    }
}

