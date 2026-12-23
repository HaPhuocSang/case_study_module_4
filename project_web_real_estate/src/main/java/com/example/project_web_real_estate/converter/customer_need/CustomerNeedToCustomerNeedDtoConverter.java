package com.example.project_web_real_estate.converter.customer_need;

import com.example.project_web_real_estate.dto.CustomerNeedDto;
import com.example.project_web_real_estate.entity.CustomerNeed;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class CustomerNeedToCustomerNeedDtoConverter implements Converter<CustomerNeed, CustomerNeedDto> {
    @Override
    public CustomerNeedDto convert(CustomerNeed need) {
        CustomerNeedDto dto = new CustomerNeedDto();
        dto.setId(need.getId());
        dto.setCustomerId(need.getCustomer().getId());
        dto.setCustomerName(need.getCustomer().getFullName());
        dto.setCustomerPhone(need.getCustomer().getPhone());
        dto.setTypeId(need.getType().getId());
        dto.setTypeName(need.getType().getName());
        dto.setCity(need.getCity());
        dto.setDistrict(need.getDistrict());
        if (need.getDirection() != null) {
            dto.setDirectionId(need.getDirection().getId());
            dto.setDirectionName(need.getDirection().getName());
        }
        dto.setMinArea(need.getMinArea());
        dto.setMaxArea(need.getMaxArea());
        dto.setBudget(need.getBudget());
        dto.setStatusId(need.getStatus().getId());
        dto.setStatusCode(need.getStatus().getCode());
        dto.setStatusName(need.getStatus().getName());
        dto.setCreatedAt(need.getCreatedAt());
        dto.setUpdatedAt(need.getUpdatedAt());
        return dto;
    }
}
