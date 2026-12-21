package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.EmployeeDto;
import com.example.project_web_real_estate.service.employee.IEmployeeService;
import com.example.project_web_real_estate.service.employee_status.IEmployeeStatusService;
import com.example.project_web_real_estate.service.gender.IGenderService;
import com.example.project_web_real_estate.service.position.IPositionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administrator/employees")
public class EmployeeController {
    private final IEmployeeService employeeService;
    private final IEmployeeStatusService  employeeStatusService;
    private final IPositionService positionService;
    private final IGenderService genderService;

    public EmployeeController(IEmployeeService employeeService, IEmployeeStatusService employeeStatusService, IPositionService positionService, IGenderService genderService) {
        this.employeeService = employeeService;
        this.employeeStatusService = employeeStatusService;
        this.positionService = positionService;
        this.genderService = genderService;
    }

    @GetMapping
    public String employeePage(@RequestParam(defaultValue = "0") Integer page, Model model) {
        Page<EmployeeDto> employeeDtoPage = employeeService.findAll(page, 10);
        model.addAttribute("employeeDtoPage", employeeDtoPage);
        model.addAttribute("page", page);
        model.addAttribute("positions", positionService.findAll());
        return "employee/list";
    }

    @GetMapping("/search")
    public String searchEmployee(@RequestParam(defaultValue = "") String employeeCode, @RequestParam(defaultValue = "") String fullName, @RequestParam(defaultValue = "") String email, @RequestParam(required = false) Long positionId, @RequestParam(defaultValue = "0") Integer page, Model model) {
        Page<EmployeeDto> employeeDtoPage = employeeService.search(employeeCode, fullName, email, positionId, page, 10);
        model.addAttribute("employeeDtoPage", employeeDtoPage);
        model.addAttribute("positions", positionService.findAll());
        model.addAttribute("page", page);
        model.addAttribute("employeeCode", employeeCode);
        model.addAttribute("fullName", fullName);
        model.addAttribute("email", email);
        model.addAttribute("positionId", positionId);
        return "employee/list";
    }

    @GetMapping("/create")
    public String createEmployee(Model model) {
        model.addAttribute("isEdit", false);
        model.addAttribute("employeeDto", new EmployeeDto());
        model.addAttribute("employeeStatuses", employeeStatusService.findAll());
        model.addAttribute("positions", positionService.findAll());
        model.addAttribute("genders", genderService.findAll());
        return "employee/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("employeeDto") EmployeeDto employeeDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("employeeStatuses", employeeStatusService.findAll());
            model.addAttribute("positions", positionService.findAll());
            model.addAttribute("genders", genderService.findAll());
            return "employee/form";
        }
        employeeService.createEmployee(employeeDto);
        redirectAttributes.addFlashAttribute("message", "Thêm mới nhân viên thành công!");
        return "redirect:/administrator/employees";
    }

    @GetMapping("/{id}/update")
    public String showUpdateForm(@PathVariable("id") String id, Model model) {
        model.addAttribute("isEdit", true);
        model.addAttribute("employeeDto", employeeService.findById(id));
        model.addAttribute("employeeStatuses", employeeStatusService.findAll());
        model.addAttribute("positions", positionService.findAll());
        model.addAttribute("genders", genderService.findAll());
        return "employee/form";
    }

    @GetMapping("/{id}/detail")
    public String showDetail(@PathVariable("id") String id, Model model) {
        model.addAttribute("employeeDto", employeeService.findById(id));
        return "employee/detail";
    }

    @PostMapping("/update")
    public String update(@Valid @ModelAttribute("employeeDto") EmployeeDto employeeDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("employeeStatuses", employeeStatusService.findAll());
            model.addAttribute("positions", positionService.findAll());
            model.addAttribute("genders", genderService.findAll());
            return "employee/form";
        }
        employeeService.updateEmployee(employeeDto);
        redirectAttributes.addFlashAttribute("message", "Cập nhật nhân viên thành công!");
        return "redirect:/administrator/employees";
    }

    @PostMapping("/delete")
    public String deleteEmployee(@RequestParam("id") String id, RedirectAttributes redirectAttributes) {
        employeeService.deleteEmployee(id);
        redirectAttributes.addFlashAttribute("message", "Xóa nhân viên thành công!");
        return "redirect:/administrator/employees";
    }
}
