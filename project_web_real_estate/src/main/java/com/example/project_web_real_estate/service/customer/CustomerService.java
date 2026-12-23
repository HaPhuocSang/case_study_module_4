package com.example.project_web_real_estate.service.customer;

import com.example.project_web_real_estate.repository.ITransactionRepository;
import com.example.project_web_real_estate.converter.customer.CustomerToCustomerDtoConverter;
import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.entity.Customer;
import com.example.project_web_real_estate.entity.CustomerType;
import com.example.project_web_real_estate.entity.Gender;
import com.example.project_web_real_estate.repository.ICustomerRepository;
import com.example.project_web_real_estate.repository.ICustomerTypeRepository;
import com.example.project_web_real_estate.repository.IGenderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CustomerService implements ICustomerService {
    private static final String BUYER = "BUYER";
    private static final String SELLER = "SELLER";

    private final ICustomerRepository customerRepository;
    private final ICustomerTypeRepository customerTypeRepository;
    private final IGenderRepository genderRepository;
    private final CustomerToCustomerDtoConverter customerToCustomerDtoConverter;
    private final ITransactionRepository transactionRepository;

    public CustomerService(ICustomerRepository customerRepository, ICustomerTypeRepository customerTypeRepository, IGenderRepository genderRepository, CustomerToCustomerDtoConverter customerToCustomerDtoConverter, ITransactionRepository transactionRepository) {
        this.customerRepository = customerRepository;
        this.customerTypeRepository = customerTypeRepository;
        this.genderRepository = genderRepository;
        this.customerToCustomerDtoConverter = customerToCustomerDtoConverter;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerDto> search(String fullName, String phone, Long typeId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        return customerRepository.searchCustomers(fullName.trim(), phone.trim(), typeId, pageable).map(customerToCustomerDtoConverter::convert);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto findById(Long id) {
        return customerToCustomerDtoConverter.convert(findCustomer(id));
    }

    @Override
    @Transactional
    public void createCustomer(CustomerDto customerDto) {
        String phone = customerDto.getPhone().trim();
        if (customerRepository.existsByPhoneAndIsDeletedFalse(phone)) {
            throw new IllegalArgumentException("Số điện thoại này đã tồn tại!");
        }
        Customer customer = new Customer();
        copyFields(customer, customerDto);
        customer.setTypes(findTypes(customerDto.getCustomerTypeIds()));
        customerRepository.save(customer);
    }

    @Override
    @Transactional
    public void updateCustomer(CustomerDto customerDto) {
        Customer customer = findCustomer(customerDto.getId());
        String phone = customerDto.getPhone().trim();
        if (customerRepository.existsByPhoneAndIsDeletedFalseAndIdNot(phone, customer.getId())) {
            throw new IllegalArgumentException("Số điện thoại này đã tồn tại!");
        }
        Set<CustomerType> newTypes = findTypes(customerDto.getCustomerTypeIds());
        if (!containsType(newTypes, SELLER) && customerRepository.countActiveRealEstates(customer.getId()) > 0) {
            throw new IllegalArgumentException("Không thể bỏ loại Người bán vì khách hàng đang sở hữu bất động sản!");
        }
        if (!containsType(newTypes, BUYER) && customerRepository.countActiveNeeds(customer.getId()) > 0) {
            throw new IllegalArgumentException("Không thể bỏ loại Người mua vì khách hàng đang có nhu cầu mua!");
        }
        if (!containsType(newTypes, BUYER) && isBuyingNow(customer.getId())) {
            throw new IllegalArgumentException("Không thể bỏ loại Người mua vì khách hàng đang có giao dịch xử lý!");
        }
        copyFields(customer, customerDto);
        customer.setTypes(newTypes);
        customerRepository.save(customer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = findCustomer(id);
        if (customerRepository.countActiveRealEstates(id) > 0) {
            throw new IllegalArgumentException("Không thể xóa vì khách hàng đang sở hữu bất động sản!");
        }
        if (customerRepository.countActiveNeeds(id) > 0) {
            throw new IllegalArgumentException("Không thể xóa vì khách hàng đang có nhu cầu mua!");
        }
        if (isBuyingNow(id)) {
            throw new IllegalArgumentException("Không thể xóa vì khách hàng đang là bên mua của giao dịch đang xử lý!");
        }
        customer.markDeleted();
        customerRepository.save(customer);
    }

    private boolean isBuyingNow(Long customerId) {
        return transactionRepository.existsByBuyerIdAndStatusCode(customerId, "PROCESSING");
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng này!"));
    }

    private void copyFields(Customer customer, CustomerDto dto) {
        customer.setFullName(dto.getFullName().trim());
        customer.setPhone(dto.getPhone().trim());
        customer.setEmail(blankToNull(dto.getEmail()));
        customer.setAddress(blankToNull(dto.getAddress()));
        customer.setIdNumber(blankToNull(dto.getIdNumber()));
        customer.setDateOfBirth(dto.getDateOfBirth());
        customer.setGender(dto.getGenderId() == null ? null : findGender(dto.getGenderId()));
    }

    private Gender findGender(Long id) {
        return genderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giới tính này!"));
    }

    private Set<CustomerType> findTypes(List<Long> ids) {
        Set<Long> distinctIds = new HashSet<>(ids);
        List<CustomerType> found = customerTypeRepository.findAllById(distinctIds);
        if (found.size() != distinctIds.size()) {
            throw new IllegalArgumentException("Loại khách hàng không hợp lệ!");
        }
        for (CustomerType type : found) {
            if (!type.isActive()) {
                throw new IllegalArgumentException("Loại khách hàng \"" + type.getName() + "\" đã ngừng sử dụng!");
            }
        }
        return new HashSet<>(found);
    }

    private boolean containsType(Set<CustomerType> types, String code) {
        return types.stream().anyMatch(type -> code.equals(type.getCode()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
