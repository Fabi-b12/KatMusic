package com.streaming.KatMusic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.streaming.KatMusic.model.User;
import com.streaming.KatMusic.service.UserService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class InicioController {

    private final UserService userService;

    @GetMapping("/")
    public String index(org.springframework.ui.Model model, java.security.Principal principal, HttpSession session) {
        if (!model.containsAttribute("User")) {
            model.addAttribute("User", new User());
        }

        if (principal != null) {
            String username = principal.getName();
            User userNow = userService.getUserByEmail(username);
            model.addAttribute("userNow", userNow);
            session.setAttribute("userNow", userNow);
            model.addAttribute("loggedIn", true);
            System.out.println("Usuario logueado: " + username);
        } else {
            model.addAttribute("loggedIn", false);
            session.removeAttribute("userNow");
        }
        return "index";
    }

    @GetMapping("/logueo")
    public String login(org.springframework.ui.Model model) {
        if (!model.containsAttribute("User")) {
            model.addAttribute("User", new User());
        }
        return "index_login";
    }

    @GetMapping("/register")
    public String register(org.springframework.ui.Model model) {
        model.addAttribute("User", new User());
        return "index_register";
    }

    @GetMapping("/planes")
    public String planes() {
        return "index_Planes";
    }

    @GetMapping("/perfil")
    public String perfil(org.springframework.ui.Model model, java.security.Principal principal) {
        if (principal != null) {
            String username = principal.getName();
            User userNow = userService.getUserByEmail(username);
            model.addAttribute("userNow", userNow);
        }
        return "index_Perfil";
    }

}
