package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.ChangePasswordDto;
import com.example.project_web_real_estate.dto.ProfileDto;
import com.example.project_web_real_estate.service.gender.IGenderService;
import com.example.project_web_real_estate.service.profile.IProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    private final IProfileService profileService;
    private final IGenderService genderService;

    public ProfileController(IProfileService profileService, IGenderService genderService) {
        this.profileService = profileService;
        this.genderService = genderService;
    }

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        model.addAttribute("profile", profileService.getProfile(authentication.getName()));
        return "profile/view";
    }

    @GetMapping("/edit")
    public String editProfile(Authentication authentication, Model model) {
        model.addAttribute("profile", profileService.getProfile(authentication.getName()));
        model.addAttribute("genders", genderService.findAll());
        return "profile/edit";
    }

    @PostMapping("/edit")
    public String edit(@Valid @ModelAttribute("profile") ProfileDto profileDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model, Authentication authentication) {
        String username = authentication.getName();
        if (bindingResult.hasErrors()) {
            ProfileDto current = profileService.getProfile(username);
            profileDto.setEmployeeCode(current.getEmployeeCode());
            profileDto.setPositionName(current.getPositionName());
            profileDto.setEmployeeStatusName(current.getEmployeeStatusName());
            model.addAttribute("genders", genderService.findAll());
            return "profile/edit";
        }
        profileService.updateProfile(username, profileDto);
        redirectAttributes.addFlashAttribute("message", "Cập nhật thông tin cá nhân thành công!");
        return "redirect:/profile";
    }

    @GetMapping("/change-password")
    public String changePassword(Model model) {
        model.addAttribute("changePassword", new ChangePasswordDto());
        return "profile/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute("changePassword") ChangePasswordDto changePasswordDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model, Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            return "profile/change-password";
        }
        profileService.changePassword(authentication.getName(), changePasswordDto);
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/login?passwordChanged";
    }

}
