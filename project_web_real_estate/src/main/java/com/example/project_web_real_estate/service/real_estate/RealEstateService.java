package com.example.project_web_real_estate.service.real_estate;

import com.example.project_web_real_estate.converter.customer.CustomerToCustomerDtoConverter;
import com.example.project_web_real_estate.converter.real_estate.RealEstateToRealEstateDtoConverter;
import com.example.project_web_real_estate.dto.CustomerDto;
import com.example.project_web_real_estate.dto.OptionDto;
import com.example.project_web_real_estate.dto.RealEstateDto;
import com.example.project_web_real_estate.entity.*;
import com.example.project_web_real_estate.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RealEstateService implements IRealEstateService {
    private static final String SELLER = "SELLER";
    private static final String AVAILABLE = "AVAILABLE";
    private static final String SOLD = "SOLD";

    private final IRealEstateRepository realEstateRepository;
    private final ICustomerRepository customerRepository;
    private final IRealEstateTypeRepository typeRepository;
    private final IRealEstateStatusRepository statusRepository;
    private final IDirectionRepository directionRepository;
    private final RealEstateToRealEstateDtoConverter realEstateConverter;
    private final CustomerToCustomerDtoConverter customerConverter;

    public RealEstateService(IRealEstateRepository realEstateRepository, ICustomerRepository customerRepository, IRealEstateTypeRepository typeRepository, IRealEstateStatusRepository statusRepository, IDirectionRepository directionRepository, RealEstateToRealEstateDtoConverter realEstateConverter, CustomerToCustomerDtoConverter customerConverter) {
        this.realEstateRepository = realEstateRepository;
        this.customerRepository = customerRepository;
        this.typeRepository = typeRepository;
        this.statusRepository = statusRepository;
        this.directionRepository = directionRepository;
        this.realEstateConverter = realEstateConverter;
        this.customerConverter = customerConverter;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RealEstateDto> search(String keyword, Long typeId, Long statusId, String city, String district, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());
        return realEstateRepository.searchRealEstates(keyword.trim(), typeId, statusId, city.trim(), district.trim(), pageable)
                .map(realEstateConverter::convert);
    }

    @Override
    @Transactional(readOnly = true)
    public RealEstateDto findById(Long id) {
        return realEstateConverter.convert(findRealEstate(id));
    }

    @Override
    @Transactional
    public Long createRealEstate(RealEstateDto dto) {
        RealEstate realEstate = new RealEstate();
        copyFields(realEstate, dto);
        realEstate.setStatus(statusRepository.findAll().stream().filter(status -> AVAILABLE.equals(status.getCode())).findFirst().orElseThrow(() -> new IllegalArgumentException("Thiếu danh mục trạng thái bất động sản!")));
        RealEstate savedRealEstate = realEstateRepository.save(realEstate);
        return savedRealEstate.getId();
    }

    @Override
    @Transactional
    public void updateRealEstate(RealEstateDto dto) {
        RealEstate realEstate = findRealEstate(dto.getId());
        if (SOLD.equals(realEstate.getStatus().getCode())) {
            throw new IllegalArgumentException("Bất động sản đã bán, chỉ được xem, không được sửa!");
        }
        if (!realEstate.getSeller().getId().equals(dto.getSellerId())
                && realEstateRepository.hasProcessingTransaction(realEstate.getId())) {
            throw new IllegalArgumentException("Bất động sản đang có giao dịch xử lý, không thể đổi chủ sở hữu!");
        }
        copyFields(realEstate, dto);
        if (dto.getStatusId() != null) {
            RealEstateStatus status = statusRepository.findById(dto.getStatusId())
                    .orElseThrow(() -> new IllegalArgumentException("Trạng thái không hợp lệ!"));
            if (!status.isActive()) {
                throw new IllegalArgumentException("Trạng thái \"" + status.getName() + "\" đã ngừng sử dụng!");
            }
            if (SOLD.equals(status.getCode())) {
                throw new IllegalArgumentException("Trạng thái \"Đã bán\" chỉ được đặt tự động khi giao dịch thành công!");
            }
            realEstate.setStatus(status);
        }
        realEstateRepository.save(realEstate);
    }

    /** Xóa mềm: giữ nguyên dữ liệu để các giao dịch cũ vẫn tra cứu được. */
    @Override
    @Transactional
    public void deleteRealEstate(Long id) {
        RealEstate realEstate = findRealEstate(id);
        if (realEstateRepository.hasProcessingTransaction(id)) {
            throw new IllegalArgumentException("Không thể xóa vì bất động sản đang có giao dịch xử lý!");
        }
        realEstate.markDeleted();
        realEstateRepository.save(realEstate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> findSellers() {
        return customerRepository.findActiveByTypeCode(SELLER).stream().map(customerConverter::convert).toList();
    }

    @Override
    public List<OptionDto> findTypes() {
        return typeRepository.findAll().stream().filter(RealEstateType::isActive)
                .map(t -> new OptionDto(t.getId(), t.getCode(), t.getName())).toList();
    }

    @Override
    public List<OptionDto> findStatuses() {
        return statusRepository.findAll().stream().filter(RealEstateStatus::isActive)
                .map(s -> new OptionDto(s.getId(), s.getCode(), s.getName())).toList();
    }

    @Override
    public List<OptionDto> findDirections() {
        return directionRepository.findAll().stream().filter(Direction::isActive)
                .map(d -> new OptionDto(d.getId(), d.getCode(), d.getName())).toList();
    }

    private RealEstate findRealEstate(Long id) {
        return realEstateRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bất động sản này!"));
    }

    private void copyFields(RealEstate realEstate, RealEstateDto dto) {
        Customer seller = customerRepository.findByIdAndIsDeletedFalse(dto.getSellerId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng bán!"));
        if (seller.getTypes().stream().noneMatch(type -> SELLER.equals(type.getCode()))) {
            throw new IllegalArgumentException("Khách hàng \"" + seller.getFullName() + "\" chưa có loại Người bán nên không thể sở hữu bất động sản!");
        }
        RealEstateType type = typeRepository.findById(dto.getTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Loại bất động sản không hợp lệ!"));
        if (!type.isActive()) {
            throw new IllegalArgumentException("Loại bất động sản \"" + type.getName() + "\" đã ngừng sử dụng!");
        }
        realEstate.setSeller(seller);
        realEstate.setType(type);
        realEstate.setDirection(dto.getDirectionId() == null ? null : directionRepository.findById(dto.getDirectionId())
                .orElseThrow(() -> new IllegalArgumentException("Hướng không hợp lệ!")));
        realEstate.setTitle(dto.getTitle().trim());
        realEstate.setCity(dto.getCity().trim());
        realEstate.setDistrict(dto.getDistrict().trim());
        realEstate.setWard(blankToNull(dto.getWard()));
        realEstate.setAddressDetail(dto.getAddressDetail().trim());
        realEstate.setArea(dto.getArea());
        realEstate.setUnitPrice(dto.getUnitPrice());
        realEstate.setNote(blankToNull(dto.getNote()));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RealEstateDto> findBySeller(Long customerId) {
        return realEstateRepository.findBySellerIdAndIsDeletedFalseOrderByIdDesc(customerId).stream().map(realEstateConverter::convert).toList();
    }
}
