package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.RealEstateDto;
import com.example.project_web_real_estate.service.real_estate.IRealEstateService;
import com.example.project_web_real_estate.service.real_estate_image.IRealEstateImageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administrator/realEstates")
public class RealEstateController {
    private final IRealEstateService realEstateService;
    private final IRealEstateImageService imageService;

    public RealEstateController(IRealEstateService realEstateService, IRealEstateImageService imageService) {
        this.realEstateService = realEstateService;
        this.imageService = imageService;
    }

    @GetMapping
    public String realEstatePage(@RequestParam(defaultValue = "") String keyword, @RequestParam(required = false) Long typeId, @RequestParam(required = false) Long statusId, @RequestParam(defaultValue = "") String city, @RequestParam(defaultValue = "") String district, @RequestParam(defaultValue = "0") Integer page, Model model) {
        Page<RealEstateDto> realEstateDtoPage = realEstateService.search(keyword, typeId, statusId, city, district, page, 10);
        model.addAttribute("realEstateDtoPage", realEstateDtoPage);
        model.addAttribute("primaryImages", imageService.findPrimaryImageUrls(realEstateDtoPage.getContent().stream().map(RealEstateDto::getId).toList()));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("typeId", typeId);
        model.addAttribute("statusId", statusId);
        model.addAttribute("city", city);
        model.addAttribute("district", district);
        model.addAttribute("types", realEstateService.findTypes());
        model.addAttribute("statuses", realEstateService.findStatuses());
        return "real_estate/list";
    }

    @GetMapping("/create")
    public String createRealEstate(@RequestParam(required = false) Long sellerId, Model model) {
        RealEstateDto realEstateDto = new RealEstateDto();
        realEstateDto.setSellerId(sellerId);
        model.addAttribute("realEstateDto", realEstateDto);
        addFormOptions(model);
        return "real_estate/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("realEstateDto") RealEstateDto realEstateDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                Long id = realEstateService.createRealEstate(realEstateDto);
                redirectAttributes.addFlashAttribute("message", "Thêm mới bất động sản thành công! Hãy thêm hình ảnh bên dưới.");
                return "redirect:/administrator/realEstates/" + id + "/detail";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }

        addFormOptions(model);
        return "real_estate/form";
    }

    @GetMapping("/{id}/update")
    public String showUpdateForm(@PathVariable("id") Long id, RedirectAttributes redirectAttributes, Model model) {
        RealEstateDto realEstateDto = realEstateService.findById(id);
        if ("SOLD".equals(realEstateDto.getStatusCode())) {
            redirectAttributes.addFlashAttribute("error", "Bất động sản đã bán, chỉ được xem, không được sửa!");
            return "redirect:/administrator/realEstates/" + id + "/detail";
        }
        model.addAttribute("realEstateDto", realEstateDto);
        addFormOptions(model);
        return "real_estate/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("realEstateDto") RealEstateDto realEstateDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                realEstateService.updateRealEstate(realEstateDto);
                redirectAttributes.addFlashAttribute("message", "Cập nhật bất động sản thành công!");
                return "redirect:/administrator/realEstates";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }
        addFormOptions(model);
        return "real_estate/form";
    }

    @GetMapping("/{id}/detail")
    public String showDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("realEstateDto", realEstateService.findById(id));
        model.addAttribute("images", imageService.findByRealEstateId(id));
        return "real_estate/detail";
    }

    @PostMapping("/delete")
    public String deleteRealEstate(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            realEstateService.deleteRealEstate(id);
            redirectAttributes.addFlashAttribute("message", "Xóa bất động sản thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administrator/realEstates";
    }

    private void addFormOptions(Model model) {
        model.addAttribute("sellers", realEstateService.findSellers());
        model.addAttribute("types", realEstateService.findTypes());
        model.addAttribute("statuses", realEstateService.findStatuses());
        model.addAttribute("directions", realEstateService.findDirections());
    }
}
