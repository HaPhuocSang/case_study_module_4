package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.service.statistical.IStatisticalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/administrator/statistical")
public class StatisticalController {
    private final IStatisticalService statisticalService;

    public StatisticalController(IStatisticalService statisticalService) {
        this.statisticalService = statisticalService;
    }

    @GetMapping
    public String statistical(@RequestParam(required = false) Integer year, @RequestParam(required = false) Integer month, Model model) {
        int currentYear = LocalDate.now().getYear();
        if (year == null) {
            year = currentYear;
        }
        try {
            model.addAttribute("statistical", statisticalService.getStatistical(year, month));
            model.addAttribute("years", statisticalService.getYearOptions());
            model.addAttribute("months", IntStream.rangeClosed(1, 12).boxed().toList());
            model.addAttribute("selectedYear", year);
            model.addAttribute("selectedMonth", month);
            model.addAttribute("currentYear", currentYear);
        }catch (IllegalArgumentException e){
            model.addAttribute("error", e.getMessage());
        }
        return "statistical/view";
    }
}
