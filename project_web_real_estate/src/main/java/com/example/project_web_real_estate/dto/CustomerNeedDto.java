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
public class CustomerNeedDto {
    private Long id;
    @NotNull(message = "Vui lòng chọn khách hàng!")
    private Long customerId;
    private String customerName;
    private String customerPhone;
    @NotNull(message = "Vui lòng chọn loại bất động sản!")
    private Long typeId;
    private String typeName;
    @NotBlank(message = "Tỉnh/thành phố không được để trống!")
    @Size(max = 100, message = "Tỉnh/thành phố tối đa 100 ký tự")
    private String city;
    @Size(max = 100, message = "Quận/huyện tối đa 100 ký tự")
    private String district;
    private Long directionId;
    private String directionName;
    @NotNull(message = "Diện tích tối thiểu không được để trống!")
    @DecimalMin(value = "0.01", message = "Diện tích tối thiểu phải lớn hơn 0!")
    @Digits(integer = 10, fraction = 2, message = "Diện tích tối đa 2 chữ số thập phân!")
    private BigDecimal minArea;
    @NotNull(message = "Diện tích tối đa không được để trống!")
    @DecimalMin(value = "0.01", message = "Diện tích tối đa phải lớn hơn 0!")
    @Digits(integer = 10, fraction = 2, message = "Diện tích tối đa 2 chữ số thập phân!")
    private BigDecimal maxArea;

    @NotNull(message = "Ngân sách không được để trống!")
    @DecimalMin(value = "1", message = "Ngân sách phải lớn hơn 0!")
    @Digits(integer = 16, fraction = 2, message = "Ngân sách không hợp lệ!")
    private BigDecimal budget;
    private Long statusId;
    private String statusCode;
    private String statusName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
