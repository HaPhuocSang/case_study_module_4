package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.TransactionDto;
import com.example.project_web_real_estate.service.real_estate.IRealEstateService;
import com.example.project_web_real_estate.service.transaction.ITransactionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/administrator/transactions")
public class TransactionController {
    private final ITransactionService transactionService;
    private final IRealEstateService realEstateService;

    public TransactionController(ITransactionService transactionService, IRealEstateService realEstateService) {
        this.transactionService = transactionService;
        this.realEstateService = realEstateService;
    }

    @GetMapping
    public String transactionPage(@RequestParam(defaultValue = "") String keyword, @RequestParam(required = false) Long statusId, @RequestParam(defaultValue = "0") Integer page, Model model) {
        model.addAttribute("transactionDtoPage", transactionService.search(keyword, statusId, page, 10));
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("statusId", statusId);
        model.addAttribute("statuses", transactionService.findStatuses());
        return "transaction/list";
    }

    @GetMapping("/create")
    public String createTransaction(@RequestParam(required = false) Long realEstateId, @RequestParam(required = false) Long buyerId, @RequestParam(required = false) Long needId, Model model) {
        TransactionDto transactionDto = new TransactionDto();
        transactionDto.setRealEstateId(realEstateId);
        transactionDto.setBuyerId(buyerId);
        transactionDto.setNeedId(needId);
        transactionDto.setCommission(BigDecimal.ZERO);
        if (realEstateId != null) {
            try {
                transactionDto.setDealValue(realEstateService.findById(realEstateId).getTotalPrice());
            } catch (IllegalArgumentException ignored) {
                // Không tìm thấy bất động sản: để trống, người dùng tự chọn
            }
        }
        model.addAttribute("transactionDto", transactionDto);
        addFormOptions(model);
        return "transaction/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("transactionDto") TransactionDto transactionDto, BindingResult bindingResult, Authentication authentication, RedirectAttributes redirectAttributes, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                Long id = transactionService.createTransaction(transactionDto, authentication.getName());
                redirectAttributes.addFlashAttribute("message", "Tạo giao dịch thành công!");
                return "redirect:/administrator/transactions/" + id + "/detail";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }
        addFormOptions(model);
        return "transaction/form";
    }

    @GetMapping("/{id}/detail")
    public String showDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("transactionDto", transactionService.findById(id));
        return "transaction/detail";
    }

    @GetMapping("/{id}/update")
    public String showUpdate(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        TransactionDto transactionDto = transactionService.findById(id);
        if (!"PROCESSING".equals(transactionDto.getStatusCode())) {
            redirectAttributes.addFlashAttribute("error", "Giao dịch đã kết thúc, không được sửa!");
            return "redirect:/administrator/transactions/" + id + "/detail";
        }
        model.addAttribute("transactionDto", transactionDto);
        addUpdateOptions(id, model);
        return "transaction/form";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable("id") Long id, @Valid @ModelAttribute("transactionDto") TransactionDto transactionDto, BindingResult bindingResult, RedirectAttributes redirectAttributes, Model model) {
        transactionDto.setId(id);
        if (!bindingResult.hasErrors()) {
            try {
                transactionService.updateTransaction(transactionDto);
                redirectAttributes.addFlashAttribute("message", "Cập nhật giao dịch thành công!");
                return "redirect:/administrator/transactions/" + id + "/detail";
            } catch (IllegalArgumentException e) {
                bindingResult.reject("business", e.getMessage());
            }
        }
        addUpdateOptions(id, model);
        return "transaction/form";
    }

    @PostMapping("/{id}/success")
    public String success(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            transactionService.completeTransaction(id);
            redirectAttributes.addFlashAttribute("message", "Giao dịch thành công, bất động sản đã chuyển sang Đã bán!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administrator/transactions/" + id + "/detail";
    }

    @PostMapping("/{id}/fail")
    public String fail(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            transactionService.failTransaction(id);
            redirectAttributes.addFlashAttribute("message", "Đã chuyển giao dịch sang Thất bại.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administrator/transactions/" + id + "/detail";
    }

    private void addUpdateOptions(Long id, Model model) {
        model.addAttribute("current", transactionService.findById(id));
        model.addAttribute("buyers", transactionService.findBuyers());
    }

    private void addFormOptions(Model model) {
        model.addAttribute("realEstates", transactionService.findTradableRealEstates());
        model.addAttribute("buyers", transactionService.findBuyers());
    }
}
