package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.service.notification.INotificationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/notifications")
public class NotificationViewController {
    private final INotificationService notificationService;

    public NotificationViewController(INotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") Integer page, Model model) {
        model.addAttribute("notifications", notificationService.findAllNotificationsUntilNow(page, 10));
        return "notification/view-list";
    }

    @GetMapping("/{id}/detail")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("notification", notificationService.findPublishedNotification(id));
        return "notification/detail";
    }
}
