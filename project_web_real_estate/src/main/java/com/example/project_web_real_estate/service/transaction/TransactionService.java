package com.example.project_web_real_estate.service.transaction;

import com.example.project_web_real_estate.entity.CustomerNeed;
import com.example.project_web_real_estate.repository.ICustomerNeedRepository;
import com.example.project_web_real_estate.repository.INeedStatusRepository;
import com.example.project_web_real_estate.service.suggestion.NeedMatcher;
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
import com.example.project_web_real_estate.entity.RealEstateStatus;
import com.example.project_web_real_estate.entity.Transaction;
import com.example.project_web_real_estate.entity.TransactionStatus;
import com.example.project_web_real_estate.repository.ICustomerRepository;
import com.example.project_web_real_estate.repository.IRealEstateStatusRepository;
import com.example.project_web_real_estate.repository.ITransactionRepository;
import com.example.project_web_real_estate.repository.ITransactionStatusRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService implements ITransactionService {
    private static final String BUYER = "BUYER";
    private static final String SELLER = "SELLER";
    private static final String AVAILABLE = "AVAILABLE";
    private static final String PROCESSING = "PROCESSING";
    private static final String SUCCESS = "SUCCESS";
    private static final String FAILED = "FAILED";
    private static final String SOLD = "SOLD";
    private static final String OPEN = "OPEN";
    private static final String FULFILLED = "FULFILLED";

    private final ITransactionRepository transactionRepository;
    private final ICustomerRepository customerRepository;
    private final ITransactionStatusRepository statusRepository;
    private final TransactionToTransactionDtoConverter transactionConverter;
    private final RealEstateToRealEstateDtoConverter realEstateConverter;
    private final CustomerToCustomerDtoConverter customerConverter;
    private final IRealEstateStatusRepository realEstateStatusRepository;

    private final ICustomerNeedRepository needRepository;
    private final INeedStatusRepository needStatusRepository;

    public TransactionService(ITransactionRepository transactionRepository, ICustomerRepository customerRepository, ITransactionStatusRepository statusRepository, TransactionToTransactionDtoConverter transactionConverter, RealEstateToRealEstateDtoConverter realEstateConverter, CustomerToCustomerDtoConverter customerConverter, IRealEstateStatusRepository realEstateStatusRepository, ICustomerNeedRepository needRepository, INeedStatusRepository needStatusRepository) {
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
        this.statusRepository = statusRepository;
        this.transactionConverter = transactionConverter;
        this.realEstateConverter = realEstateConverter;
        this.customerConverter = customerConverter;
        this.realEstateStatusRepository = realEstateStatusRepository;
        this.needRepository = needRepository;
        this.needStatusRepository = needStatusRepository;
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
        // Khóa nhu cầu ngay từ đầu để một nhu cầu không bị tạo hai giao dịch cùng lúc
        CustomerNeed need = dto.getNeedId() == null ? null : needRepository.lockNeed(dto.getNeedId())
                .orElseThrow(() -> new IllegalArgumentException("Nhu cầu không tồn tại!"));
        if (!AVAILABLE.equals(realEstate.getStatus().getCode())) {
            throw new IllegalArgumentException("Bất động sản đang ở trạng thái \"" + realEstate.getStatus().getName() + "\", không thể đưa vào giao dịch!");
        }
        if (transactionRepository.existsByRealEstateIdAndStatusCode(realEstate.getId(), PROCESSING)) {
            throw new IllegalArgumentException("Bất động sản này đã có giao dịch đang xử lý!");
        }

        Customer seller = realEstate.getSeller();
        checkSeller(seller);
        Customer buyer = findValidBuyer(dto.getBuyerId(), seller);
        checkMoney(dto.getDealValue(), dto.getCommission());
        if (need != null) {
            checkNeed(need, buyer, realEstate);
        }
        Employee employee = transactionRepository.findCurrentEmployee(username)
                .orElseThrow(() -> new IllegalArgumentException("Tài khoản đăng nhập chưa có hồ sơ nhân viên nên không thể tạo giao dịch!"));
        TransactionStatus processing = findStatus(PROCESSING);

        Transaction transaction = new Transaction();
        transaction.setRealEstate(realEstate);
        transaction.setBuyer(buyer);
        transaction.setSeller(seller);
        transaction.setEmployee(employee);
        transaction.setDealValue(dto.getDealValue());
        transaction.setCommission(dto.getCommission());
        transaction.setStatus(processing);
        transaction.setNeed(need);
        transaction.setNote(blankToNull(dto.getNote()));
        transaction.setCode("TMP-" + UUID.randomUUID().toString().substring(0, 20));
        transaction = transactionRepository.save(transaction);
        transaction.setCode(String.format("GD%06d", transaction.getId()));
        return transactionRepository.save(transaction).getId();
    }

    /** Chỉ sửa được bên mua, giá trị, hoa hồng, ghi chú. Muốn đổi bất động sản thì hủy và tạo giao dịch mới. */
    @Override
    @Transactional
    public void updateTransaction(TransactionDto dto) {
        Transaction transaction = lockProcessingTransaction(dto.getId());
        Customer buyer = findValidBuyer(dto.getBuyerId(), transaction.getSeller());
        if (transaction.getNeed() != null && !transaction.getNeed().getCustomer().getId().equals(buyer.getId())) {
            throw new IllegalArgumentException("Giao dịch tạo từ gợi ý nên không được đổi bên mua!");
        }
        checkMoney(dto.getDealValue(), dto.getCommission());

        transaction.setBuyer(buyer);
        transaction.setDealValue(dto.getDealValue());
        transaction.setCommission(dto.getCommission());
        transaction.setNote(blankToNull(dto.getNote()));
        transactionRepository.save(transaction);
    }

    /** Giao dịch thành công và bất động sản chuyển "Đã bán" trong cùng một transaction CSDL. */
    @Override
    @Transactional
    public void completeTransaction(Long id) {
        Transaction transaction = lockProcessingTransaction(id);
        // Kiểm tra lại toàn bộ quy tắc vì dữ liệu có thể đã đổi từ lúc tạo giao dịch
        RealEstate realEstate = transactionRepository.lockRealEstate(transaction.getRealEstate().getId())
                .filter(r -> !Boolean.TRUE.equals(r.getIsDeleted()))
                .orElseThrow(() -> new IllegalArgumentException("Bất động sản không tồn tại hoặc đã bị xóa!"));
        String realEstateCode = realEstate.getStatus().getCode();
        if (!AVAILABLE.equals(realEstateCode) && !PROCESSING.equals(realEstateCode)) {
            throw new IllegalArgumentException("Bất động sản đang ở trạng thái \"" + realEstate.getStatus().getName() + "\", không thể hoàn tất giao dịch!");
        }
        Customer seller = transaction.getSeller();
        if (!seller.getId().equals(realEstate.getSeller().getId())) {
            throw new IllegalArgumentException("Bên bán không còn là chủ sở hữu bất động sản!");
        }
        checkSeller(seller);
        findValidBuyer(transaction.getBuyer().getId(), seller);

        RealEstateStatus sold = realEstateStatusRepository.findAll().stream()
                .filter(status -> SOLD.equals(status.getCode())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Thiếu danh mục trạng thái bất động sản \"Đã bán\"!"));
        realEstate.setStatus(sold);
        if (transaction.getNeed() != null) {
            transaction.getNeed().setStatus(needStatusRepository.findAll().stream()
                    .filter(status -> FULFILLED.equals(status.getCode())).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Thiếu danh mục trạng thái nhu cầu \"Đã đáp ứng\"!")));
        }
        close(transaction, SUCCESS);
    }

    /** Giao dịch thất bại: không đụng tới trạng thái bất động sản. */
    @Override
    @Transactional
    public void failTransaction(Long id) {
        close(lockProcessingTransaction(id), FAILED);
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

    private void checkNeed(CustomerNeed need, Customer buyer, RealEstate realEstate) {
        if (Boolean.TRUE.equals(need.getIsDeleted()) || !OPEN.equals(need.getStatus().getCode())) {
            throw new IllegalArgumentException("Nhu cầu này đã bị xóa hoặc không còn mở!");
        }
        if (transactionRepository.existsByNeedIdAndStatusCode(need.getId(), PROCESSING)) {
            throw new IllegalArgumentException("Nhu cầu này đã có giao dịch đang xử lý!");
        }
        if (!need.getCustomer().getId().equals(buyer.getId()) || !NeedMatcher.matches(need, realEstate)) {
            throw new IllegalArgumentException("Bên mua hoặc bất động sản không khớp với nhu cầu được gợi ý!");
        }
    }

    private Transaction lockProcessingTransaction(Long id) {
        Transaction transaction = transactionRepository.lockTransaction(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giao dịch này!"));
        if (!PROCESSING.equals(transaction.getStatus().getCode())) {
            throw new IllegalArgumentException("Giao dịch đã kết thúc, chỉ được xem, không được thay đổi!");
        }
        return transaction;
    }

    private void close(Transaction transaction, String statusCode) {
        transaction.setStatus(findStatus(statusCode));
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    private TransactionStatus findStatus(String code) {
        return statusRepository.findAll().stream()
                .filter(status -> code.equals(status.getCode())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Thiếu danh mục trạng thái giao dịch: " + code));
    }

    private void checkSeller(Customer seller) {
        if (Boolean.TRUE.equals(seller.getIsDeleted()) || !hasType(seller, SELLER)) {
            throw new IllegalArgumentException("Chủ sở hữu bất động sản không còn là khách hàng có loại Người bán!");
        }
    }

    private Customer findValidBuyer(Long buyerId, Customer seller) {
        Customer buyer = customerRepository.findByIdAndIsDeletedFalse(buyerId)
                .orElseThrow(() -> new IllegalArgumentException("Bên mua không tồn tại hoặc đã bị xóa!"));
        if (!hasType(buyer, BUYER)) {
            throw new IllegalArgumentException("Khách hàng \"" + buyer.getFullName() + "\" chưa có loại Người mua nên không thể làm bên mua!");
        }
        if (buyer.getId().equals(seller.getId())) {
            throw new IllegalArgumentException("Bên mua và bên bán phải là hai khách hàng khác nhau!");
        }
        return buyer;
    }

    private void checkMoney(BigDecimal dealValue, BigDecimal commission) {
        if (commission.compareTo(dealValue) > 0) {
            throw new IllegalArgumentException("Hoa hồng không được lớn hơn giá trị giao dịch!");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private boolean hasType(Customer customer, String code) {
        return customer.getTypes().stream().anyMatch(type -> code.equals(type.getCode()));
    }
}
