package com.example.project_web_real_estate.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
public class RealEstateDto {
    private Long id;
    @NotBlank(message = "Tiêu đề không được để trống!")
    @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
    private String title;
    @NotNull(message = "Vui lòng chọn loại bất động sản!")
    private Long typeId;
    private String typeName;
    @NotNull(message = "Vui lòng chọn khách hàng bán!")
    private Long sellerId;
    private String sellerName;
    private String sellerPhone;
    @NotBlank(message = "Tỉnh/thành phố không được để trống!")
    @Size(max = 100, message = "Tỉnh/thành phố tối đa 100 ký tự")
    private String city;
    @NotBlank(message = "Quận/huyện không được để trống!")
    @Size(max = 100, message = "Quận/huyện tối đa 100 ký tự")
    private String district;
    @Size(max = 100, message = "Phường/xã tối đa 100 ký tự")
    private String ward;
    @NotBlank(message = "Địa chỉ chi tiết không được để trống!")
    @Size(max = 255, message = "Địa chỉ chi tiết tối đa 255 ký tự")
    private String addressDetail;
    private String fullAddress;
    private Long directionId;
    private String directionName;
    @NotNull(message = "Diện tích không được để trống!")
    @DecimalMin(value = "0.01", message = "Diện tích phải lớn hơn 0!")
    @Digits(integer = 10, fraction = 2, message = "Diện tích tối đa 2 chữ số thập phân!")
    private BigDecimal area;

    @NotNull(message = "Giá mỗi m² không được để trống!")
    @DecimalMin(value = "1", message = "Giá mỗi m² phải lớn hơn 0!")
    @Digits(integer = 16, fraction = 2, message = "Giá mỗi m² không hợp lệ!")
    private BigDecimal unitPrice;

    private BigDecimal totalPrice;
    private Long statusId;
    private String statusCode;
    private String statusName;
    @Size(max = 2000, message = "Ghi chú tối đa 2000 ký tự")
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
