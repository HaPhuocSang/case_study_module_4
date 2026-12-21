package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.service.statistical.IStatisticalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/administrator/dashboard")
public class AdminDashboardController {
    private final IStatisticalService statisticalService;

    public AdminDashboardController(IStatisticalService statisticalService) {
        this.statisticalService = statisticalService;
    }

    @GetMapping
    public String adminDashboard(Model model){
        int currentYear = LocalDate.now().getYear();
        model.addAttribute("statistical", statisticalService.getStatistical(currentYear, null));
        model.addAttribute("currentYear", currentYear);
        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("pageTitle", "Dashboard");
        model.addAttribute("years", statisticalService.getYearOptions());
        model.addAttribute("months", IntStream.rangeClosed(1, 12).boxed().toList());
        return "administrator/dashboard";
    }
}
