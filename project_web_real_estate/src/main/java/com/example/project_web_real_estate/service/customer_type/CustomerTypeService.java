package com.example.project_web_real_estate.service.customer_type;

import com.example.project_web_real_estate.converter.customer_type.CustomerTypeToCustomerTypeDtoConverter;
import com.example.project_web_real_estate.dto.CustomerTypeDto;
import com.example.project_web_real_estate.entity.CustomerType;
import com.example.project_web_real_estate.repository.ICustomerTypeRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerTypeService implements ICustomerTypeService {
    private final ICustomerTypeRepository customerTypeRepository;
    private final CustomerTypeToCustomerTypeDtoConverter customerTypeToCustomerTypeDtoConverter;

    public CustomerTypeService(ICustomerTypeRepository customerTypeRepository, CustomerTypeToCustomerTypeDtoConverter customerTypeToCustomerTypeDtoConverter) {
        this.customerTypeRepository = customerTypeRepository;
        this.customerTypeToCustomerTypeDtoConverter = customerTypeToCustomerTypeDtoConverter;
    }


    @Override
    public Iterable<CustomerTypeDto> findAll() {
        List<CustomerTypeDto> customerTypeDtos = new ArrayList<>();
        for (CustomerType customerType : customerTypeRepository.findAll()) {
            if (customerType.isActive()) {
                customerTypeDtos.add(customerTypeToCustomerTypeDtoConverter.convert(customerType));
            }
        }
        return customerTypeDtos;
    }
}
