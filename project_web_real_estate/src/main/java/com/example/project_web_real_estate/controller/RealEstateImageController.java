package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.service.real_estate_image.IRealEstateImageService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/administrator/realEstates/{id}/images")
public class RealEstateImageController {
    private final IRealEstateImageService imageService;

    public RealEstateImageController(IRealEstateImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping
    public String upload(@PathVariable("id") Long id, @RequestParam("files") List<MultipartFile> files, RedirectAttributes redirectAttributes) {
        return run(id, redirectAttributes, "Tải ảnh lên thành công!", () -> imageService.upload(id, files));
    }

    @PostMapping("/{imageId}/primary")
    public String setPrimary(@PathVariable("id") Long id, @PathVariable("imageId") Long imageId, RedirectAttributes redirectAttributes) {
        return run(id, redirectAttributes, "Đã đặt ảnh đại diện!", () -> imageService.setPrimary(id, imageId));
    }

    @PostMapping("/{imageId}/delete")
    public String delete(@PathVariable("id") Long id, @PathVariable("imageId") Long imageId, RedirectAttributes redirectAttributes) {
        return run(id, redirectAttributes, "Xóa ảnh thành công!", () -> imageService.delete(id, imageId));
    }

    private String run(Long id, RedirectAttributes redirectAttributes, String successMessage, Runnable action) {
        try {
            action.run();
            redirectAttributes.addFlashAttribute("message", successMessage);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administrator/realEstates/" + id + "/detail";
    }
}
