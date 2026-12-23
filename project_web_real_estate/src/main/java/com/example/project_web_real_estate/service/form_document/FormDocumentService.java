package com.example.project_web_real_estate.service.form_document;

import com.example.project_web_real_estate.config.FileStorage;
import com.example.project_web_real_estate.converter.form_document.FormDocumentToFormDocumentDtoConverter;
import com.example.project_web_real_estate.dto.FormDocumentDto;
import com.example.project_web_real_estate.entity.Employee;
import com.example.project_web_real_estate.entity.FormDocument;
import com.example.project_web_real_estate.repository.IEmployeeRepository;
import com.example.project_web_real_estate.repository.IFormDocumentRepository;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class FormDocumentService implements IFormDocumentService {
    private final IEmployeeRepository employeeRepository;
    private final IFormDocumentRepository formDocumentRepository;
    private final FileStorage fileStorage;
    private final FormDocumentToFormDocumentDtoConverter formDocumentToFormDocumentDtoConverter;

    public FormDocumentService(IEmployeeRepository employeeRepository, IFormDocumentRepository formDocumentRepository, FileStorage fileStorage, FormDocumentToFormDocumentDtoConverter formDocumentToFormDocumentDtoConverter) {
        this.employeeRepository = employeeRepository;
        this.formDocumentRepository = formDocumentRepository;
        this.fileStorage = fileStorage;
        this.formDocumentToFormDocumentDtoConverter = formDocumentToFormDocumentDtoConverter;
    }

    private FormDocument getActive(String formDocumentCode) {
        FormDocument formDocument = formDocumentCode == null ? null : formDocumentRepository.findNotDeletedByFormDocumentCode(formDocumentCode);
        if (formDocument == null) {
            throw new IllegalArgumentException("Không tìm thấy hồ sơ biểu mẫu này!");
        }
        return formDocument;
    }

    private String cleanName(String name) {
        String cleaned = StringUtils.getFilename(StringUtils.cleanPath(name == null ? "" : name));
        return cleaned.isBlank() ? "tai-lieu" : cleaned;
    }

    private String generateFormDocumentCode() {
        String formDocumentCode;
        do {
            int randomNumber = (int) (Math.random() * 900) + 100;
            formDocumentCode = "BM-" + randomNumber;
        } while (formDocumentRepository.existsById(formDocumentCode));
        return formDocumentCode;
    }

    @Override
    public Page<FormDocumentDto> findAll(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("updatedAt").descending());
        return formDocumentRepository.findAllNotDeleted(pageable).map(formDocumentToFormDocumentDtoConverter::convert);
    }

    @Override
    public Page<FormDocumentDto> search(String keyword, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("updatedAt").descending());
        return formDocumentRepository.searchNotDeleted(keyword, pageable).map(formDocumentToFormDocumentDtoConverter::convert);
    }


    @Override
    public FormDocumentDto findById(String formDocumentCode) {
        return formDocumentToFormDocumentDtoConverter.convert(getActive(formDocumentCode));
    }

    @Override
    @Transactional
    public void create(FormDocumentDto formDocumentDto, MultipartFile file, String username) {
        Employee employee = employeeRepository.findEmployeeNotDeletedByAccountUsername(username);
        if (employee == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên này!");
        }
        String storedName;
        try {
            storedName = fileStorage.save(file);
        } catch (IOException e) {
            throw new IllegalArgumentException("Thêm mới tài liệu không thành công!");
        }
        FormDocument formDocument = new FormDocument();
        formDocument.setFormDocumentCode(generateFormDocumentCode());
        formDocument.setTitle(formDocumentDto.getTitle());
        formDocument.setDescription(formDocumentDto.getDescription());
        formDocument.setOriginalFileName(cleanName(file.getOriginalFilename()));
        formDocument.setStoredFileName(storedName);
        formDocument.setEmployee(employee);
        formDocument.setIsDeleted(false);
        formDocumentRepository.save(formDocument);
    }

    @Override
    @Transactional
    public void update(FormDocumentDto formDocumentDto, MultipartFile file, String username) {
        Employee employee = employeeRepository.findEmployeeNotDeletedByAccountUsername(username);
        if (employee == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên này!");
        }
        FormDocument formDocument = getActive(formDocumentDto.getFormDocumentCode());
        formDocument.setTitle(formDocumentDto.getTitle());
        formDocument.setDescription(formDocumentDto.getDescription());
        String oldName = null;
        if (file != null && !file.isEmpty()) {
            oldName = formDocument.getStoredFileName();
            try {
                formDocument.setStoredFileName(fileStorage.save(file));
                formDocument.setOriginalFileName(cleanName(file.getOriginalFilename()));
            } catch (IOException e) {
                throw new IllegalArgumentException("Cập nhật tài liệu không thành công!");
            }
        }
        formDocumentRepository.save(formDocument);
        if (oldName != null) {
            fileStorage.delete(oldName);
        }
    }

    @Override
    @Transactional
    public void delete(String formDocumentCode, String username) {
        Employee employee = employeeRepository.findEmployeeNotDeletedByAccountUsername(username);
        if (employee == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên này!");
        }
        FormDocument formDocument = formDocumentRepository.findNotDeletedByFormDocumentCode(formDocumentCode);
        if (formDocument == null) {
            throw new IllegalArgumentException("Không tìm thấy tài liệu này!");
        }
        formDocument.setIsDeleted(true);
        formDocument.setEmployee(employee);
        formDocumentRepository.save(formDocument);
    }

    @Override
    public Resource loadFile(String formDocumentCode) {
        return fileStorage.load(getActive(formDocumentCode).getStoredFileName());
    }
}
