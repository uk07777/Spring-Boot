package com.example.water.controller;

import com.example.water.model.UserModel;
import com.example.water.repo.UserRepo;
import com.example.water.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepo userRepo;

    // ---------- LOGIN ----------

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // ---------- SIGNUP ----------

    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new UserModel());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(UserModel user, Model model) {

        try {
            userService.register(user);
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "signup";
        }
    }

    // ---------- DASHBOARD ----------

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        String email = auth.getName();

        UserModel user = userRepo.findByEmail(email).get();

        model.addAttribute("name", user.getName());

        return "dashboard";
    }

}

