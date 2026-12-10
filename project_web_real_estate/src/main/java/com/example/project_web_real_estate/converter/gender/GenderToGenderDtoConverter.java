package com.example.project_web_real_estate.converter.gender;

import com.example.project_web_real_estate.dto.GenderDto;
import com.example.project_web_real_estate.entity.Gender;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class GenderToGenderDtoConverter implements Converter<Gender, GenderDto> {
    @Override
    public GenderDto convert(Gender gender) {
        return new GenderDto(gender.getId(), gender.getGenderName());
    }
}
