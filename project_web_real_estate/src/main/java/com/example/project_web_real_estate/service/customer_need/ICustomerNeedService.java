package com.example.project_web_real_estate.service.customer_need;

import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.dto.CustomerNeedDto;
import com.example.project_web_real_estate.dto.OptionDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ICustomerNeedService {
    Page<CustomerNeedDto> search(String keyword, Long typeId, Long statusId, String city, String district, Integer page, Integer size);
    CustomerNeedDto findById(Long id);
    void createNeed(CustomerNeedDto needDto);
    void updateNeed(CustomerNeedDto needDto);
    void deleteNeed(Long id);

    List<CustomerDto> findBuyers();
    List<OptionDto> findStatuses();
    List<CustomerNeedDto> findByCustomer(Long customerId);
}
