package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.RealEstateDto;
import com.example.project_web_real_estate.service.notification.INotificationService;
import com.example.project_web_real_estate.service.real_estate.IRealEstateService;
import com.example.project_web_real_estate.service.real_estate_image.IRealEstateImageService;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
@RequestMapping("/")
public class HomeController {
    private static final Set<String> SUPPORT_TOPICS = Set.of("account", "contract", "change-password", "transaction");
    private static final int PAGE_SIZE = 10;
    private final INotificationService notificationService;
    private final IRealEstateService realEstateService;
    private final IRealEstateImageService realEstateImageService;

    public HomeController(INotificationService notificationService, IRealEstateService realEstateService, IRealEstateImageService realEstateImageService) {
        this.notificationService = notificationService;
        this.realEstateService = realEstateService;
        this.realEstateImageService = realEstateImageService;
    }

    @GetMapping
    public String home(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("latestNotifications", notificationService.findAllNotificationsUntilNow(0, 5).getContent());
        }
        Page<RealEstateDto> realEstatePage = realEstateService.search("", null, null, "", "", 0, PAGE_SIZE);
        model.addAttribute("realEstatePage", realEstatePage);
        model.addAttribute("primaryImages", realEstateImageService.findPrimaryImageUrls(realEstatePage.getContent().stream().map(RealEstateDto::getId).toList()));
        model.addAttribute("types", realEstateService.findTypes());
        return "index";
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false, defaultValue = "") String keyword, @RequestParam(required = false) Long typeId, @RequestParam(required = false) Long statusId, @RequestParam(required = false, defaultValue = "") String city, @RequestParam(required = false, defaultValue = "") String district, @RequestParam(defaultValue = "0") int page, Model model) {
        page = Math.max(page, 0);
        Page<RealEstateDto> realEstatePage = realEstateService.search(keyword, typeId, statusId, city, district, page, PAGE_SIZE);
        model.addAttribute("realEstatePage", realEstatePage);
        model.addAttribute("primaryImages", realEstateImageService.findPrimaryImageUrls(realEstatePage.getContent().stream().map(RealEstateDto::getId).toList()));
        model.addAttribute("types", realEstateService.findTypes());
        model.addAttribute("statuses", realEstateService.findStatuses());
        model.addAttribute("keyword", keyword);
        model.addAttribute("typeId", typeId);
        model.addAttribute("statusId", statusId);
        model.addAttribute("city", city);
        model.addAttribute("district", district);
        return "search";
    }

    @GetMapping("/real-estates/{id}/detail")
    public String detail(@PathVariable("id") Long id, Model model) {
        RealEstateDto realEstate = realEstateService.findById(id);
        if (realEstate == null) {
            return "redirect:/";
        }
        model.addAttribute("realEstate", realEstate);
        model.addAttribute("images", realEstateImageService.findByRealEstateId(id));

        return "detail";
    }

    @GetMapping("/support")
    public String support() {
        return "support/support";
    }

    @GetMapping("/support/{topic}/detail")
    public String support(@PathVariable("topic") String topic, Model model, Authentication authentication) {
        return SUPPORT_TOPICS.contains(topic) ? "support/" + topic : "redirect:/support";
    }
}
