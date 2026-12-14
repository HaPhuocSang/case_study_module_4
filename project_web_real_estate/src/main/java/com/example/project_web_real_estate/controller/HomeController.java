package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.service.notification.INotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Set;

@Controller
@RequestMapping("/")
public class HomeController {
    private static final Set<String> SUPPORT_TOPICS = Set.of("account", "contract", "change-password", "transaction");
    private final INotificationService notificationService;

    public HomeController(INotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String home(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("latestNotifications", notificationService.findAllNotificationsUntilNow(0,5).getContent());
        }
        return "index";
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
