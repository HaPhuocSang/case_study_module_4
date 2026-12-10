package com.example.project_web_real_estate.service.position;

import com.example.project_web_real_estate.converter.position.PositionToPositionDtoConverter;
import com.example.project_web_real_estate.dto.PositionDto;
import com.example.project_web_real_estate.entity.Position;
import com.example.project_web_real_estate.repository.IPositionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PositionService implements IPositionService{
    private final IPositionRepository positionRepository;
    private final PositionToPositionDtoConverter positionToPositionDtoConverter;

    public PositionService(IPositionRepository positionRepository, PositionToPositionDtoConverter positionToPositionDtoConverter) {
        this.positionRepository = positionRepository;
        this.positionToPositionDtoConverter = positionToPositionDtoConverter;
    }

    @Override
    public Iterable<PositionDto> findAll() {
        List<Position> positions = positionRepository.findAll();
        List<PositionDto> positionDtos = new ArrayList<>();
        for (Position position : positions) {
            positionDtos.add(positionToPositionDtoConverter.convert(position));
        }
        return positionDtos;
    }
}
