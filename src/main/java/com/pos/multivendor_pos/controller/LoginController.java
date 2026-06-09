package com.pos.multivendor_pos.controller;

import com.pos.multivendor_pos.entity.User;
import com.pos.multivendor_pos.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String loginPage() {

        return "login";
    }

    @PostMapping("/login")
    public String login(

            @RequestParam String username,
            @RequestParam String password,

            HttpSession session,

            Model model) {

        User user =
                userRepository
                        .findByUsernameAndPassword(
                                username,
                                password
                        );

        if(user == null) {

            model.addAttribute(
                    "error",
                    "Invalid Username or Password"
            );

            return "login";
        }

        session.setAttribute(
                "loggedUser",
                user
        );

        return "redirect:/dashboard";
    }

    @GetMapping("/logout")
        public String logout() {

        return "redirect:/";

        }

    @PostMapping("/register")
    public String register(

            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String username,
            @RequestParam String password,

            Model model) {

        if(userRepository.existsByUsername(username)) {

            model.addAttribute(
                    "error",
                    "Username already exists"
            );

            return "login";
        }

        if(userRepository.existsByEmail(email)) {

            model.addAttribute(
                    "error",
                    "Email already exists"
            );

            return "login";
        }

        User user = new User();

        user.setFull_name(fullName);

        user.setEmail(email);

        user.setUsername(username);

        user.setPassword(password);

        user.setRole("user");

        userRepository.save(user);

        model.addAttribute(
                "success",
                "Account created successfully"
        );

        return "login";
    }
}