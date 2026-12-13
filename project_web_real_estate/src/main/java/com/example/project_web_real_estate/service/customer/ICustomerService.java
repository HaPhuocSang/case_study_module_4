package com.example.project_web_real_estate.service.customer;

import com.example.project_web_real_estate.dto.CustomerDto;
import org.springframework.data.domain.Page;

public interface ICustomerService {
    Page<CustomerDto> search(String fullName, String phone, Long typeId, Integer page, Integer size);
    CustomerDto findById(Long id);
    void createCustomer(CustomerDto customerDto);
    void updateCustomer(CustomerDto customerDto);
    void deleteCustomer(Long id);
}
