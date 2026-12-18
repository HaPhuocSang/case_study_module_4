package com.example.project_web_real_estate.converter.real_estate;

import com.example.project_web_real_estate.dto.RealEstateDto;
import com.example.project_web_real_estate.entity.RealEstate;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class RealEstateToRealEstateDtoConverter implements Converter<RealEstate, RealEstateDto> {
    @Override
    public RealEstateDto convert(RealEstate realEstate) {
        RealEstateDto dto = new RealEstateDto();
        dto.setId(realEstate.getId());
        dto.setTitle(realEstate.getTitle());
        dto.setTypeId(realEstate.getType().getId());
        dto.setTypeName(realEstate.getType().getName());
        dto.setSellerId(realEstate.getSeller().getId());
        dto.setSellerName(realEstate.getSeller().getFullName());
        dto.setSellerPhone(realEstate.getSeller().getPhone());
        dto.setCity(realEstate.getCity());
        dto.setDistrict(realEstate.getDistrict());
        dto.setWard(realEstate.getWard());
        dto.setAddressDetail(realEstate.getAddressDetail());
        dto.setFullAddress(Stream.of(realEstate.getAddressDetail(), realEstate.getWard(), realEstate.getDistrict(), realEstate.getCity())
                .filter(s -> s != null && !s.isBlank()).collect(Collectors.joining(", ")));
        if (realEstate.getDirection() != null) {
            dto.setDirectionId(realEstate.getDirection().getId());
            dto.setDirectionName(realEstate.getDirection().getName());
        }
        dto.setArea(realEstate.getArea());
        dto.setUnitPrice(realEstate.getUnitPrice());
        dto.setTotalPrice(realEstate.getTotalPrice());
        dto.setStatusId(realEstate.getStatus().getId());
        dto.setStatusCode(realEstate.getStatus().getCode());
        dto.setStatusName(realEstate.getStatus().getName());
        dto.setNote(realEstate.getNote());
        dto.setCreatedAt(realEstate.getCreatedAt());
        dto.setUpdatedAt(realEstate.getUpdatedAt());
        return dto;
    }
}
