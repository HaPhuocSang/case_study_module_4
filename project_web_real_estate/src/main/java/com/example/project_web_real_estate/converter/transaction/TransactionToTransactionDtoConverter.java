package com.example.project_web_real_estate.converter.transaction;

import com.example.project_web_real_estate.dto.TransactionDto;
import com.example.project_web_real_estate.entity.Transaction;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class TransactionToTransactionDtoConverter implements Converter<Transaction, TransactionDto> {
    @Override
    public TransactionDto convert(Transaction transaction) {
        TransactionDto dto = new TransactionDto();
        dto.setId(transaction.getId());
        dto.setCode(transaction.getCode());
        dto.setRealEstateId(transaction.getRealEstate().getId());
        dto.setRealEstateTitle(transaction.getRealEstate().getTitle());
        dto.setRealEstateDeleted(Boolean.TRUE.equals(transaction.getRealEstate().getIsDeleted()));
        dto.setBuyerId(transaction.getBuyer().getId());
        dto.setBuyerName(transaction.getBuyer().getFullName());
        dto.setBuyerPhone(transaction.getBuyer().getPhone());
        dto.setBuyerDeleted(Boolean.TRUE.equals(transaction.getBuyer().getIsDeleted()));
        dto.setSellerId(transaction.getSeller().getId());
        dto.setSellerName(transaction.getSeller().getFullName());
        dto.setSellerPhone(transaction.getSeller().getPhone());
        dto.setSellerDeleted(Boolean.TRUE.equals(transaction.getSeller().getIsDeleted()));
        dto.setEmployeeCode(transaction.getEmployee().getEmployeeCode());
        dto.setEmployeeName(transaction.getEmployee().getFullName());
        dto.setDealValue(transaction.getDealValue());
        dto.setCommission(transaction.getCommission());
        dto.setNote(transaction.getNote());
        dto.setNeedId(transaction.getNeed() == null ? null : transaction.getNeed().getId());
        dto.setStatusId(transaction.getStatus().getId());
        dto.setStatusCode(transaction.getStatus().getCode());
        dto.setStatusName(transaction.getStatus().getName());
        dto.setCompletedAt(transaction.getCompletedAt());
        dto.setCreatedAt(transaction.getCreatedAt());
        dto.setUpdatedAt(transaction.getUpdatedAt());
        return dto;
    }
}
