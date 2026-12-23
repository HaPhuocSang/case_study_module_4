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
public class TransactionDto {
    private Long id;
    private String code;
    @NotNull(message = "Vui lòng chọn bất động sản!")
    private Long realEstateId;
    private String realEstateTitle;
    private boolean realEstateDeleted;
    @NotNull(message = "Vui lòng chọn bên mua!")
    private Long buyerId;
    private String buyerName;
    private String buyerPhone;
    private boolean buyerDeleted;
    private Long sellerId;
    private String sellerName;
    private String sellerPhone;
    private boolean sellerDeleted;
    private String employeeCode;
    private String employeeName;
    @NotNull(message = "Giá trị giao dịch không được để trống!")
    @DecimalMin(value = "1", message = "Giá trị giao dịch phải lớn hơn 0!")
    @Digits(integer = 16, fraction = 2, message = "Giá trị giao dịch không hợp lệ!")
    private BigDecimal dealValue;

    @NotNull(message = "Hoa hồng không được để trống (nhập 0 nếu chưa có)!")
    @DecimalMin(value = "0", message = "Hoa hồng không được âm!")
    @Digits(integer = 16, fraction = 2, message = "Hoa hồng không hợp lệ!")
    private BigDecimal commission;
    @Size(max = 2000, message = "Ghi chú tối đa 2000 ký tự!")
    private String note;
    private Long needId;
    private Long statusId;
    private String statusCode;
    private String statusName;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
