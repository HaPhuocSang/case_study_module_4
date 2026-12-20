package com.example.project_web_real_estate.service.form_document;

import com.example.project_web_real_estate.dto.FormDocumentDto;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

public interface IFormDocumentService {
    Page<FormDocumentDto> findAll(Integer page, Integer size);
    Page<FormDocumentDto> search(String keyword, Integer page, Integer size);
    FormDocumentDto findById(String formDocumentCode);
    void create(FormDocumentDto formDocumentDto, MultipartFile file, String username);
    void update(FormDocumentDto formDocumentDto, MultipartFile file, String username);
    void delete(String formDocumentCode, String username);
    Resource loadFile(String formDocumentCode);
}
