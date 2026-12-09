package com.example.project_web_real_estate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", defaultValue = "")String error, Model model) {
        model.addAttribute("error", error);
        return "login";
    }
    @GetMapping
    public String index(Model model) {
        return "index";
    }
    @GetMapping("/403")
    public String error403() {
        return "403";
    }
}
