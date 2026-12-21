package com.example.project_web_real_estate.controller;

import com.example.project_web_real_estate.dto.FormDocumentDto;
import com.example.project_web_real_estate.service.form_document.IFormDocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/administrator/formDocuments")
public class FormDocumentController {
    private final IFormDocumentService formDocumentService;

    public FormDocumentController(IFormDocumentService formDocumentService) {
        this.formDocumentService = formDocumentService;
    }

    @GetMapping
    public String index(@RequestParam(defaultValue = "0") Integer page, Model model) {
        model.addAttribute("formDocuments", formDocumentService.findAll(page, 10));
        return "formDocument/list";
    }

    @GetMapping("/search")
    public String index(@RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "") String keyword, Model model) {
        model.addAttribute("formDocuments", formDocumentService.search(keyword.trim(), page, 10));
        model.addAttribute("keyword", keyword);
        return "formDocument/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("formDocument", new FormDocumentDto());
        model.addAttribute("isEdit", false);
        return "formDocument/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("formDocument") FormDocumentDto formDocumentDto, BindingResult bindingResult, @RequestParam(value = "file", required = false) MultipartFile file, Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "formDocument/form";
        }
        try {
            formDocumentService.create(formDocumentDto, file, authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Thêm hồ sơ biểu mẫu thành công");
            return "redirect:/administrator/formDocuments";
        } catch (IllegalArgumentException e) {
            model.addAttribute("formError", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("formError", "Không lưu được tệp, vui lòng thử lại!");
        }
        return "formDocument/form";
    }

    @GetMapping("/{formDocumentCode}/download")
    public ResponseEntity<Resource> download(@PathVariable("formDocumentCode") String formDocumentCode) {
        return sendFile(formDocumentCode, false);
    }

    @GetMapping("/{formDocumentCode}/view")                // dùng cho nút In: PDF mở ngay trong trình duyệt
    public ResponseEntity<Resource> view(@PathVariable("formDocumentCode") String formDocumentCode) {
        return sendFile(formDocumentCode, true);
    }

    private ResponseEntity<Resource> sendFile(String formDocumentCode, boolean inline) {
        FormDocumentDto doc = formDocumentService.findById(formDocumentCode);
        Resource file = formDocumentService.loadFile(formDocumentCode);
        MediaType type = MediaTypeFactory.getMediaType(file).orElse(MediaType.APPLICATION_OCTET_STREAM);
        boolean canShowInline = inline && type.equals(MediaType.APPLICATION_PDF);
        ContentDisposition disposition = (canShowInline ? ContentDisposition.inline() : ContentDisposition.attachment()).filename(doc.getOriginalFileName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok().contentType(type).header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString()).body(file);
    }

    @GetMapping("/{formDocumentCode}/edit")
    public String showEditForm(@PathVariable("formDocumentCode") String formDocumentCode, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("formDocument", formDocumentService.findById(formDocumentCode));
        model.addAttribute("isEdit", true);
        return "formDocument/form";
    }

    @PostMapping("/edit")
    public String edit(@Valid @ModelAttribute("formDocument") FormDocumentDto dto, BindingResult bindingResult, @RequestParam(value = "file", required = false) MultipartFile file, Model model, RedirectAttributes redirectAttributes, Authentication authentication) {
        if (!bindingResult.hasErrors()) {
            try {
                formDocumentService.update(dto, file, authentication.getName());
                redirectAttributes.addFlashAttribute("message", "Sửa hồ sơ biểu mẫu thành công");
                return "redirect:/administrator/formDocuments";
            } catch (IllegalArgumentException e) {
                model.addAttribute("formError", e.getMessage());
            } catch (Exception e) {
                model.addAttribute("formError", "Không lưu được tệp, vui lòng thử lại");
            }
        }
        model.addAttribute("isEdit", true);
        return "formDocument/form";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam("formDocumentCode") String formDocumentCode, RedirectAttributes redirectAttributes, Authentication authentication) {
        try {
            formDocumentService.delete(formDocumentCode, authentication.getName());
            redirectAttributes.addFlashAttribute("message", "Xóa thành công");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/administrator/formDocuments";
    }
}
