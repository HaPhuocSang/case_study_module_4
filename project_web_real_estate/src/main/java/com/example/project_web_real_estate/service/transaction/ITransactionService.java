package com.example.project_web_real_estate.service.transaction;

import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.dto.OptionDto;
import com.example.project_web_real_estate.dto.RealEstateDto;
import com.example.project_web_real_estate.dto.TransactionDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ITransactionService {
    Page<TransactionDto> search(String keyword, Long statusId, Integer page, Integer size);
    TransactionDto findById(Long id);

    Long createTransaction(TransactionDto transactionDto, String username);

    void updateTransaction(TransactionDto transactionDto);
    void completeTransaction(Long id);
    void failTransaction(Long id);

    List<RealEstateDto> findTradableRealEstates();
    List<CustomerDto> findBuyers();
    List<OptionDto> findStatuses();
}
