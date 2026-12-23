package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.service.real_estate.IRealEstateService;
import com.example.project_web_real_estate.service.customer_need.ICustomerNeedService;
import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.service.customer.ICustomerService;
import com.example.project_web_real_estate.service.customer_type.ICustomerTypeService;
import com.example.project_web_real_estate.service.gender.IGenderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administrator/customers")
public class CustomerController {
    private final ICustomerService customerService;
    private final ICustomerTypeService customerTypeService;
    private final IGenderService genderService;

    private final IRealEstateService realEstateService;
    private final ICustomerNeedService needService;

    public CustomerController(ICustomerService customerService, ICustomerTypeService customerTypeService, IGenderService genderService, IRealEstateService realEstateService, ICustomerNeedService needService) {
        this.customerService = customerService;
        this.customerTypeService = customerTypeService;
        this.genderService = genderService;
        this.realEstateService = realEstateService;
        this.needService = needService;
    }

    @GetMapping
    public String customerPage(@RequestParam(defaultValue = "") String fullName, @RequestParam(defaultValue = "") String phone, @RequestParam(required = false) Long typeId, @RequestParam(defaultValue = "0") Integer page, Model model) {
        Page<CustomerDto> customerDtoPage = customerService.search(fullName, phone, typeId, page, 10);
        model.addAttribute("customerDtoPage", customerDtoPage);
        model.addAttribute("page", page);
        model.addAttribute("fullName", fullName);
        model.addAttribute("phone", phone);
        model.addAttribute("typeId", typeId);
        model.addAttribute("customerTypes", customerTypeService.findAll());
        return "customer/list";
    }

    @GetMapping("/create")
    public String createCustomer(Model model) {
        model.addAttribute("customerDto", new CustomerDto());
        addFormOptions(model);
        return "customer/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("customerDto") CustomerDto customerDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                customerService.createCustomer(customerDto);
                redirectAttributes.addFlashAttribute("message", "Thêm mới khách hàng thành công!");
                return "redirect:/administrator/customers";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }
        addFormOptions(model);
        return "customer/form";
    }

    @GetMapping("/{id}/update")
    public String showUpdateForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("customerDto", customerService.findById(id));
        addFormOptions(model);
        return "customer/form";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("customerDto") CustomerDto customerDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                customerService.updateCustomer(customerDto);
                redirectAttributes.addFlashAttribute("message", "Cập nhật khách hàng thành công!");
                return "redirect:/administrator/customers";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }
        addFormOptions(model);
        return "customer/form";
    }

    @GetMapping("/{id}/detail")
    public String showDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("customerDto", customerService.findById(id));
        model.addAttribute("realEstates", realEstateService.findBySeller(id));
        model.addAttribute("needs", needService.findByCustomer(id));
        return "customer/detail";
    }

    @PostMapping("/delete")
    public String deleteCustomer(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("message", "Xóa khách hàng thành công!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administrator/customers";
    }

    private void addFormOptions(Model model) {
        model.addAttribute("genders", genderService.findAll());
        model.addAttribute("customerTypes", customerTypeService.findAll());
    }
}
