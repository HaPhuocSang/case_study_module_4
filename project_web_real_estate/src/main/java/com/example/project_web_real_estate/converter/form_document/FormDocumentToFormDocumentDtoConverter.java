package com.example.project_web_real_estate.converter.form_document;

import com.example.project_web_real_estate.dto.FormDocumentDto;
import com.example.project_web_real_estate.entity.FormDocument;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class FormDocumentToFormDocumentDtoConverter implements Converter<FormDocument, FormDocumentDto> {
    @Override
    public FormDocumentDto convert(FormDocument formDocument) {
        return new FormDocumentDto(formDocument.formDocumentCode, formDocument.getTitle(), formDocument.getDescription(), formDocument.getOriginalFileName(), formDocument.getEmployee().getEmployeeCode(), formDocument.getEmployee().getFullName());
    }
}
