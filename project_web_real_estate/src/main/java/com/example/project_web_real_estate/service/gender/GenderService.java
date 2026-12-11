package com.example.project_web_real_estate.service.gender;

import com.example.project_web_real_estate.converter.gender.GenderToGenderDtoConverter;
import com.example.project_web_real_estate.dto.GenderDto;
import com.example.project_web_real_estate.entity.Gender;
import com.example.project_web_real_estate.repository.IGenderRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GenderService implements IGenderService{
    private final IGenderRepository genderRepository;
    private final GenderToGenderDtoConverter genderToGenderDtoConverter;
    public GenderService(IGenderRepository genderRepository, GenderToGenderDtoConverter genderToGenderDtoConverter) {
        this.genderRepository = genderRepository;
        this.genderToGenderDtoConverter = genderToGenderDtoConverter;
    }
    @Override
    public Iterable<GenderDto> findAll() {
        List<Gender> genders = genderRepository.findAll();
        List<GenderDto> genderDtos = new ArrayList<>();
        for(Gender gender : genders){
            genderDtos.add(genderToGenderDtoConverter.convert(gender));
        }
        return genderDtos;
    }
}
