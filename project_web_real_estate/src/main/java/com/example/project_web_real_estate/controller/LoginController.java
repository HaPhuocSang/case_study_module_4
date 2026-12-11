package com.example.project_web_real_estate.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
public class LoginController {
    private static final Map<String, String> LOGIN_ERRORS = Map.of(
            "emptyBoth", "Tài khoản và mật khẩu không được để trống!",
            "emptyUsername", "Tài khoản không được để trống!",
            "emptyPassword", "Mật khẩu không được để trống!",
            "badCredentials", "Sai mật khẩu. Xin mời nhập lại!",
            "unknown", "Đăng nhập thất bại. Vui lòng thử lại sau!");
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", defaultValue = "")String error, Model model) {
        model.addAttribute("error", LOGIN_ERRORS.get(error));
        return "login";
    }
    @GetMapping
    public String index() {
        return "index";
    }
    @GetMapping("/403")
    public String error403() {
        return "403";
    }
}
