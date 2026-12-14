package com.example.project_web_real_estate.converter.customer_type;

import com.example.project_web_real_estate.dto.CustomerTypeDto;
import com.example.project_web_real_estate.entity.CustomerType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class CustomerTypeToCustomerTypeDtoConverter implements Converter<CustomerType, CustomerTypeDto> {
    @Override
    public CustomerTypeDto convert(CustomerType customerType) {
        return new CustomerTypeDto(customerType.getId(), customerType.getCode(), customerType.getName());
    }
}
