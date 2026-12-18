package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.CustomerNeedDto;
import com.example.project_web_real_estate.service.customer_need.ICustomerNeedService;
import com.example.project_web_real_estate.service.real_estate.IRealEstateService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administrator/customerNeeds")
public class CustomerNeedController {
    private final ICustomerNeedService needService;
    private final IRealEstateService realEstateService;

    public CustomerNeedController(ICustomerNeedService needService, IRealEstateService realEstateService) {
        this.needService = needService;
        this.realEstateService = realEstateService;
    }

    @GetMapping
    public String needPage(@RequestParam(defaultValue = "") String keyword, @RequestParam(required = false) Long typeId, @RequestParam(required = false) Long statusId, @RequestParam(defaultValue = "") String city, @RequestParam(defaultValue = "") String district, @RequestParam(defaultValue = "0") Integer page, Model model) {
        model.addAttribute("needDtoPage", needService.search(keyword, typeId, statusId, city, district, page, 10));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("typeId", typeId);
        model.addAttribute("statusId", statusId);
        model.addAttribute("city", city);
        model.addAttribute("district", district);
        model.addAttribute("types", realEstateService.findTypes());
        model.addAttribute("statuses", needService.findStatuses());
        return "customer_need/list";
    }

    @GetMapping("/create")
    public String createNeed(@RequestParam(required = false) Long customerId, Model model) {
        CustomerNeedDto needDto = new CustomerNeedDto();
        needDto.setCustomerId(customerId);
        model.addAttribute("needDto", needDto);
        addFormOptions(model);
        return "customer_need/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("needDto") CustomerNeedDto needDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                needService.createNeed(needDto);
                redirectAttributes.addFlashAttribute("message", "Thêm mới nhu cầu thành công!");
                return "redirect:/administrator/customerNeeds";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }
        addFormOptions(model);
        return "customer_need/form";
    }

    @GetMapping("/{id}/update")
    public String showUpdateForm(@PathVariable("id") Long id, RedirectAttributes redirectAttributes, Model model) {
        CustomerNeedDto needDto = needService.findById(id);
        if ("FULFILLED".equals(needDto.getStatusCode())) {
            redirectAttributes.addFlashAttribute("error", "Nhu cầu đã được đáp ứng, chỉ được xem, không được sửa!");
            return "redirect:/administrator/customerNeeds/" + id + "/detail";
        }
        model.addAttribute("needDto", needDto);
        addFormOptions(model);
        return "customer_need/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("needDto") CustomerNeedDto needDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                needService.updateNeed(needDto);
                redirectAttributes.addFlashAttribute("message", "Cập nhật nhu cầu thành công!");
                return "redirect:/administrator/customerNeeds";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }
        addFormOptions(model);
        return "customer_need/form";
    }

    @GetMapping("/{id}/detail")
    public String showDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("needDto", needService.findById(id));
        return "customer_need/detail";
    }

    @PostMapping("/delete")
    public String deleteNeed(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            needService.deleteNeed(id);
            redirectAttributes.addFlashAttribute("message", "Xóa nhu cầu thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administrator/customerNeeds";
    }

    private void addFormOptions(Model model) {
        model.addAttribute("buyers", needService.findBuyers());
        model.addAttribute("types", realEstateService.findTypes());
        model.addAttribute("directions", realEstateService.findDirections());
        model.addAttribute("statuses", needService.findStatuses());
    }
}
