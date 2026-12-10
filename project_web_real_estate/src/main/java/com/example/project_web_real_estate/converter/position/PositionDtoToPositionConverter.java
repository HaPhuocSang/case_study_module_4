package com.example.project_web_real_estate.converter.position;

import com.example.project_web_real_estate.dto.PositionDto;
import com.example.project_web_real_estate.entity.Position;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class PositionDtoToPositionConverter implements Converter<PositionDto, Position> {
    @Override
    public Position convert(PositionDto positionDto) {
        return new Position(positionDto.getId(), positionDto.getPositionName());
    }
}
