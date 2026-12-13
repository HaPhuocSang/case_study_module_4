package com.example.project_web_real_estate.converter.customer;

import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.entity.Customer;
import com.example.project_web_real_estate.entity.CustomerType;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class CustomerToCustomerDtoConverter implements Converter<Customer, CustomerDto> {
    @Override
    public CustomerDto convert(Customer customer) {
        CustomerDto dto = new CustomerDto();
        dto.setId(customer.getId());
        dto.setFullName(customer.getFullName());
        dto.setPhone(customer.getPhone());
        dto.setEmail(customer.getEmail());
        dto.setAddress(customer.getAddress());
        dto.setIdNumber(customer.getIdNumber());
        dto.setDateOfBirth(customer.getDateOfBirth());
        if (customer.getGender() != null) {
            dto.setGenderId(customer.getGender().getId());
            dto.setGenderName(customer.getGender().getGenderName());
        }
        List<CustomerType> types = customer.getTypes().stream()
                .sorted(Comparator.comparing(CustomerType::getId)).toList();
        dto.setCustomerTypeIds(types.stream().map(CustomerType::getId).toList());
        dto.setCustomerTypeNames(types.stream().map(CustomerType::getName).toList());
        dto.setCreatedAt(customer.getCreatedAt());
        dto.setUpdatedAt(customer.getUpdatedAt());
        return dto;
    }
}
