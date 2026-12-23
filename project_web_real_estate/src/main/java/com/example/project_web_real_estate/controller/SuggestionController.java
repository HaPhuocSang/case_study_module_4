package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.service.customer_need.ICustomerNeedService;
import com.example.project_web_real_estate.service.real_estate.IRealEstateService;
import com.example.project_web_real_estate.service.suggestion.ISuggestionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class SuggestionController {
    private final ISuggestionService suggestionService;
    private final ICustomerNeedService needService;
    private final IRealEstateService realEstateService;

    public SuggestionController(ISuggestionService suggestionService, ICustomerNeedService needService, IRealEstateService realEstateService) {
        this.suggestionService = suggestionService;
        this.needService = needService;
        this.realEstateService = realEstateService;
    }

    @GetMapping("/administrator/customerNeeds/{id}/suggestions")
    public String forNeed(@PathVariable("id") Long id, Model model) {
        model.addAttribute("needDto", needService.findById(id));
        model.addAttribute("realEstates", suggestionService.findRealEstatesForNeed(id));
        return "suggestion/real-estates";
    }

    @GetMapping("/administrator/realEstates/{id}/suggestions")
    public String forRealEstate(@PathVariable("id") Long id, Model model) {
        model.addAttribute("realEstateDto", realEstateService.findById(id));
        model.addAttribute("needs", suggestionService.findNeedsForRealEstate(id));
        return "suggestion/needs";
    }
}
