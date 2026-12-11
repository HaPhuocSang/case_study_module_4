package com.example.project_web_real_estate.converter.position;

import com.example.project_web_real_estate.dto.PositionDto;
import com.example.project_web_real_estate.entity.Position;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class PositionToPositionDtoConverter implements Converter<Position, PositionDto> {
    @Override
    public PositionDto convert(Position position) {
        return new PositionDto(position.getId(), position.getPositionName());
    }
}
