package com.example.project_web_real_estate.service.transaction;

import com.example.project_web_real_estate.converter.customer.CustomerToCustomerDtoConverter;
import com.example.project_web_real_estate.converter.real_estate.RealEstateToRealEstateDtoConverter;
import com.example.project_web_real_estate.converter.transaction.TransactionToTransactionDtoConverter;
import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.dto.OptionDto;
import com.example.project_web_real_estate.dto.RealEstateDto;
import com.example.project_web_real_estate.dto.TransactionDto;
import com.example.project_web_real_estate.entity.Customer;
import com.example.project_web_real_estate.entity.Employee;
import com.example.project_web_real_estate.entity.RealEstate;
import com.example.project_web_real_estate.entity.Transaction;
import com.example.project_web_real_estate.entity.TransactionStatus;
import com.example.project_web_real_estate.repository.ICustomerRepository;
import com.example.project_web_real_estate.repository.ITransactionRepository;
import com.example.project_web_real_estate.repository.ITransactionStatusRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TransactionService implements ITransactionService {
    private static final String BUYER = "BUYER";
    private static final String SELLER = "SELLER";
    private static final String AVAILABLE = "AVAILABLE";
    private static final String PROCESSING = "PROCESSING";

    private final ITransactionRepository transactionRepository;
    private final ICustomerRepository customerRepository;
    private final ITransactionStatusRepository statusRepository;
    private final TransactionToTransactionDtoConverter transactionConverter;
    private final RealEstateToRealEstateDtoConverter realEstateConverter;
    private final CustomerToCustomerDtoConverter customerConverter;

    public TransactionService(ITransactionRepository transactionRepository, ICustomerRepository customerRepository, ITransactionStatusRepository statusRepository, TransactionToTransactionDtoConverter transactionConverter, RealEstateToRealEstateDtoConverter realEstateConverter, CustomerToCustomerDtoConverter customerConverter) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.statusRepository = statusRepository;
        this.transactionConverter = transactionConverter;
        this.realEstateConverter = realEstateConverter;
        this.customerConverter = customerConverter;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionDto> search(String keyword, Long statusId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return transactionRepository.searchTransactions(keyword.trim(), statusId, pageable).map(transactionConverter::convert);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionDto findById(Long id) {
        return transactionConverter.convert(transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giao dịch này!")));
    }

    @Override
    @Transactional
    public Long createTransaction(TransactionDto dto, String username) {
        // Khóa dòng bất động sản để kiểm tra và tạo giao dịch không bị chen ngang bởi giao dịch khác
        RealEstate realEstate = transactionRepository.lockRealEstate(dto.getRealEstateId())
                .filter(r -> !Boolean.TRUE.equals(r.getIsDeleted()))
                .orElseThrow(() -> new IllegalArgumentException("Bất động sản không tồn tại hoặc đã bị xóa!"));
        if (!AVAILABLE.equals(realEstate.getStatus().getCode())) {
            throw new IllegalArgumentException("Bất động sản đang ở trạng thái \"" + realEstate.getStatus().getName() + "\", không thể đưa vào giao dịch!");
        }
        if (transactionRepository.existsByRealEstateIdAndStatusCode(realEstate.getId(), PROCESSING)) {
            throw new IllegalArgumentException("Bất động sản này đã có giao dịch đang xử lý!");
        }

        Customer seller = realEstate.getSeller();
        if (Boolean.TRUE.equals(seller.getIsDeleted()) || !hasType(seller, SELLER)) {
            throw new IllegalArgumentException("Chủ sở hữu bất động sản không còn là khách hàng có loại Người bán!");
        }
        Customer buyer = customerRepository.findByIdAndIsDeletedFalse(dto.getBuyerId())
                .orElseThrow(() -> new IllegalArgumentException("Bên mua không tồn tại hoặc đã bị xóa!"));
        if (!hasType(buyer, BUYER)) {
            throw new IllegalArgumentException("Khách hàng \"" + buyer.getFullName() + "\" chưa có loại Người mua nên không thể làm bên mua!");
        }
        if (buyer.getId().equals(seller.getId())) {
            throw new IllegalArgumentException("Bên mua và bên bán phải là hai khách hàng khác nhau!");
        }
        if (dto.getCommission().compareTo(dto.getDealValue()) > 0) {
            throw new IllegalArgumentException("Hoa hồng không được lớn hơn giá trị giao dịch!");
        }
        Employee employee = transactionRepository.findCurrentEmployee(username)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản đăng nhập chưa có hồ sơ nhân viên nên không thể tạo giao dịch!"));
        TransactionStatus processing = statusRepository.findAll().stream()
                .filter(status -> PROCESSING.equals(status.getCode())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Thiếu danh mục trạng thái giao dịch!"));

        Transaction transaction = new Transaction();
        transaction.setRealEstate(realEstate);
        transaction.setBuyer(buyer);
        transaction.setSeller(seller);
        transaction.setEmployee(employee);
        transaction.setDealValue(dto.getDealValue());
        transaction.setCommission(dto.getCommission());
        transaction.setStatus(processing);
        transaction.setCode("TMP-" + UUID.randomUUID().toString().substring(0, 20));
        transaction = transactionRepository.save(transaction);
        transaction.setCode(String.format("GD%06d", transaction.getId()));
        return transactionRepository.save(transaction).getId();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RealEstateDto> findTradableRealEstates() {
        return transactionRepository.findTradableRealEstates().stream().map(realEstateConverter::convert).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> findBuyers() {
        return customerRepository.findActiveByTypeCode(BUYER).stream().map(customerConverter::convert).toList();
    }

    @Override
    public List<OptionDto> findStatuses() {
        return statusRepository.findAll().stream().filter(TransactionStatus::isActive)
                .map(s -> new OptionDto(s.getId(), s.getCode(), s.getName())).toList();
    }

    private boolean hasType(Customer customer, String code) {
        return customer.getTypes().stream().anyMatch(type -> code.equals(type.getCode()));
    }
}
