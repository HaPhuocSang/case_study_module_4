package com.example.project_web_real_estate.converter.gender;

import com.example.project_web_real_estate.dto.GenderDto;
import com.example.project_web_real_estate.entity.Gender;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class GenderDtoToGenderConverter implements Converter<GenderDto, Gender> {
    @Override
    public Gender convert(GenderDto genderDto) {
        return new Gender(genderDto.getId(), genderDto.getGenderName());
    }
}
