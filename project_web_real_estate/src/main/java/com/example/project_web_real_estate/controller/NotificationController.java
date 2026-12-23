package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.NotificationDto;
import com.example.project_web_real_estate.service.notification.INotificationService;
import com.example.project_web_real_estate.service.notification_type.INotificationTypeService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administrator/notifications")
public class NotificationController {
    private final INotificationService notificationService;
    private final INotificationTypeService notificationTypeService;

    public NotificationController(INotificationService notificationService, INotificationTypeService notificationTypeService) {
        this.notificationService = notificationService;
        this.notificationTypeService = notificationTypeService;
    }

    @GetMapping
    public String findAllNotifications(@RequestParam(defaultValue = "0") Integer page, Model model) {
        model.addAttribute("notifications", notificationService.findAll(page, 10));
        model.addAttribute("page", page);
        return "notification/list";
    }

    @GetMapping("/create")
    public String createNotification(Model model) {
        model.addAttribute("notificationType", notificationTypeService.findAll());
        model.addAttribute("notification", new NotificationDto());
        return "notification/form";
    }

    @PostMapping("/create")
    public String createNotification(@Valid @ModelAttribute("notification")NotificationDto notificationDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model, Authentication authentication) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("notificationType", notificationTypeService.findAll());
            return "notification/form";
        }
        String username = authentication.getName();
        notificationService.createNotification(notificationDto, username);
        redirectAttributes.addFlashAttribute("message", "Thêm mới thông báo thành công!");
        return "redirect:/administrator/notifications";
    }

    @GetMapping("/{id}/edit")
    public String editNotification(@PathVariable("id") Long id, Model model) {
        model.addAttribute("notificationType", notificationTypeService.findAll());
        model.addAttribute("notification", notificationService.findNotification(id));
        return "notification/form";
    }

    @PostMapping("/edit")
    public String editNotification(@Valid @ModelAttribute("notification")NotificationDto notificationDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model, Authentication authentication) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("notificationType", notificationTypeService.findAll());
            return "notification/form";
        }
        String username = authentication.getName();
        notificationService.updateNotification(notificationDto, username);
        redirectAttributes.addFlashAttribute("message", "Cập nhật thông báo thành công!");
        return "redirect:/administrator/notifications";
    }

    @PostMapping("/delete")
    public String deleteNotification(@RequestParam("id") Long id, RedirectAttributes redirectAttributes, Authentication authentication) {
        String username = authentication.getName();
        notificationService.deleteNotification(id, username);
        redirectAttributes.addFlashAttribute("message", "Xóa thông báo thành công!");
        return "redirect:/administrator/notifications";
    }

    @GetMapping("/{id}/detail")
    public String detailNotification(@PathVariable Long id, Model model) {
        model.addAttribute("notification", notificationService.findNotification(id));
        return "notification/detail";
    }
}
