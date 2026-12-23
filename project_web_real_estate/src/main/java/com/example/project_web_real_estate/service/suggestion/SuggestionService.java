package com.example.project_web_real_estate.service.suggestion;

import com.example.project_web_real_estate.converter.customer_need.CustomerNeedToCustomerNeedDtoConverter;
import com.example.project_web_real_estate.converter.real_estate.RealEstateToRealEstateDtoConverter;
import com.example.project_web_real_estate.dto.CustomerNeedDto;
import com.example.project_web_real_estate.dto.RealEstateDto;
import com.example.project_web_real_estate.entity.CustomerNeed;
import com.example.project_web_real_estate.entity.RealEstate;
import com.example.project_web_real_estate.repository.ICustomerNeedRepository;
import com.example.project_web_real_estate.repository.ITransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class SuggestionService implements ISuggestionService {
    private final ICustomerNeedRepository needRepository;
    private final ITransactionRepository transactionRepository;
    private final RealEstateToRealEstateDtoConverter realEstateConverter;
    private final CustomerNeedToCustomerNeedDtoConverter needConverter;

    public SuggestionService(ICustomerNeedRepository needRepository, ITransactionRepository transactionRepository,
                             RealEstateToRealEstateDtoConverter realEstateConverter, CustomerNeedToCustomerNeedDtoConverter needConverter) {
        this.needRepository = needRepository;
        this.transactionRepository = transactionRepository;
        this.realEstateConverter = realEstateConverter;
        this.needConverter = needConverter;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RealEstateDto> findRealEstatesForNeed(Long needId) {
        // Nhu cầu đã đóng hoặc đang có giao dịch xử lý sẽ không nằm trong danh sách đang mở
        return needRepository.findOpenNeeds().stream()
                .filter(need -> need.getId().equals(needId)).findFirst()
                .map(need -> transactionRepository.findTradableRealEstates().stream()
                        .filter(realEstate -> NeedMatcher.matches(need, realEstate))
                        .sorted(Comparator.comparing(RealEstate::getTotalPrice))
                        .map(realEstateConverter::convert).toList())
                .orElse(List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerNeedDto> findNeedsForRealEstate(Long realEstateId) {
        return transactionRepository.findTradableRealEstates().stream()
                .filter(realEstate -> realEstate.getId().equals(realEstateId)).findFirst()
                .map(realEstate -> needRepository.findOpenNeeds().stream()
                        .filter(need -> NeedMatcher.matches(need, realEstate))
                        .sorted(Comparator.comparing(CustomerNeed::getBudget).reversed())
                        .map(needConverter::convert).toList())
                .orElse(List.of());
    }
}
