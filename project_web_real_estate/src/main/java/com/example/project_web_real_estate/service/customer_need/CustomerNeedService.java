package com.example.project_web_real_estate.service.customer_need;

import com.example.project_web_real_estate.converter.customer.CustomerToCustomerDtoConverter;
import com.example.project_web_real_estate.converter.customer_need.CustomerNeedToCustomerNeedDtoConverter;
import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.dto.CustomerNeedDto;
import com.example.project_web_real_estate.dto.OptionDto;
import com.example.project_web_real_estate.entity.Customer;
import com.example.project_web_real_estate.entity.CustomerNeed;
import com.example.project_web_real_estate.entity.NeedStatus;
import com.example.project_web_real_estate.entity.RealEstateType;
import com.example.project_web_real_estate.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerNeedService implements ICustomerNeedService {
    private static final String BUYER = "BUYER";
    private static final String OPEN = "OPEN";
    private static final String FULFILLED = "FULFILLED";

    private final ICustomerNeedRepository needRepository;
    private final ICustomerRepository customerRepository;
    private final IRealEstateTypeRepository typeRepository;
    private final IDirectionRepository directionRepository;
    private final INeedStatusRepository statusRepository;
    private final CustomerNeedToCustomerNeedDtoConverter needConverter;
    private final CustomerToCustomerDtoConverter customerConverter;

    private final ITransactionRepository transactionRepository;

    public CustomerNeedService(ICustomerNeedRepository needRepository, ICustomerRepository customerRepository, IRealEstateTypeRepository typeRepository, IDirectionRepository directionRepository, INeedStatusRepository statusRepository, CustomerNeedToCustomerNeedDtoConverter needConverter, CustomerToCustomerDtoConverter customerConverter, ITransactionRepository transactionRepository) {
        this.needRepository = needRepository;
        this.customerRepository = customerRepository;
        this.typeRepository = typeRepository;
        this.directionRepository = directionRepository;
        this.statusRepository = statusRepository;
        this.needConverter = needConverter;
        this.customerConverter = customerConverter;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerNeedDto> search(String keyword, Long typeId, Long statusId, String city, String district, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        return needRepository.searchNeeds(keyword.trim(), typeId, statusId, city.trim(), district.trim(), pageable)
                .map(needConverter::convert);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerNeedDto findById(Long id) {
        return needConverter.convert(findNeed(id));
    }

    @Override
    @Transactional
    public void createNeed(CustomerNeedDto dto) {
        CustomerNeed need = new CustomerNeed();
        copyFields(need, dto);
        need.setStatus(statusRepository.findAll().stream()
                .filter(status -> OPEN.equals(status.getCode())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Thiếu danh mục trạng thái nhu cầu!")));
        needRepository.save(need);
    }

    @Override
    @Transactional
    public void updateNeed(CustomerNeedDto dto) {
        CustomerNeed need = findNeed(dto.getId());
        if (FULFILLED.equals(need.getStatus().getCode())) {
            throw new IllegalArgumentException("Nhu cầu đã được đáp ứng, chỉ được xem, không được sửa!");
        }
        checkNotTrading(need.getId());
        copyFields(need, dto);
        if (dto.getStatusId() != null) {
            NeedStatus status = statusRepository.findById(dto.getStatusId())
                    .orElseThrow(() -> new IllegalArgumentException("Trạng thái không hợp lệ!"));
            if (!status.isActive()) {
                throw new IllegalArgumentException("Trạng thái \"" + status.getName() + "\" đã ngừng sử dụng!");
            }
            if (FULFILLED.equals(status.getCode())) {
                throw new IllegalArgumentException("Trạng thái \"Đã đáp ứng\" chỉ được đặt tự động khi giao dịch thành công!");
            }
            need.setStatus(status);
        }
        needRepository.save(need);
    }

    @Override
    @Transactional
    public void deleteNeed(Long id) {
        CustomerNeed need = findNeed(id);
        checkNotTrading(id);
        need.markDeleted();
        needRepository.save(need);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> findBuyers() {
        return customerRepository.findActiveByTypeCode(BUYER).stream().map(customerConverter::convert).toList();
    }

    @Override
    public List<OptionDto> findStatuses() {
        return statusRepository.findAll().stream().filter(NeedStatus::isActive)
                .map(s -> new OptionDto(s.getId(), s.getCode(), s.getName())).toList();
    }

    private void checkNotTrading(Long needId) {
        if (transactionRepository.existsByNeedIdAndStatusCode(needId, "PROCESSING")) {
            throw new IllegalArgumentException("Nhu cầu đang có giao dịch xử lý, không thể sửa hoặc xóa!");
        }
    }

    private CustomerNeed findNeed(Long id) {
        return needRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhu cầu này!"));
    }

    private void copyFields(CustomerNeed need, CustomerNeedDto dto) {
        if (dto.getMinArea().compareTo(dto.getMaxArea()) > 0) {
            throw new IllegalArgumentException("Diện tích tối thiểu không được lớn hơn diện tích tối đa!");
        }
        Customer customer = customerRepository.findByIdAndIsDeletedFalse(dto.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng này!"));
        if (customer.getTypes().stream().noneMatch(type -> BUYER.equals(type.getCode()))) {
            throw new IllegalArgumentException("Khách hàng \"" + customer.getFullName() + "\" chưa có loại Người mua nên không thể tạo nhu cầu mua!");
        }
        RealEstateType type = typeRepository.findById(dto.getTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Loại bất động sản không hợp lệ!"));
        if (!type.isActive()) {
            throw new IllegalArgumentException("Loại bất động sản \"" + type.getName() + "\" đã ngừng sử dụng!");
        }
        need.setCustomer(customer);
        need.setType(type);
        need.setCity(dto.getCity().trim());
        need.setDistrict(dto.getDistrict() == null || dto.getDistrict().isBlank() ? null : dto.getDistrict().trim());
        need.setDirection(dto.getDirectionId() == null ? null : directionRepository.findById(dto.getDirectionId())
                .orElseThrow(() -> new IllegalArgumentException("Hướng không hợp lệ!")));
        need.setMinArea(dto.getMinArea());
        need.setMaxArea(dto.getMaxArea());
        need.setBudget(dto.getBudget());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerNeedDto> findByCustomer(Long customerId) {
        return needRepository.findByCustomerIdAndIsDeletedFalseOrderByIdDesc(customerId).stream().map(needConverter::convert).toList();
    }
}
