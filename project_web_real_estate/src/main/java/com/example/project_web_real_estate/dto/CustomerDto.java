package com.example.project_web_real_estate.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
public class CustomerDto {
    private Long id;
    @NotBlank(message = "Họ và tên không được để trống!")
    @Size(max = 100, message = "Họ và tên tối đa 100 ký tự")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "Họ và tên không được chứa ký tự đặc biệt")
    private String fullName;
    @NotBlank(message = "Số điện thoại không được để trống!")
    @Pattern(regexp = "^0[0-9]{9}$", message = "Số điện thoại không đúng định dạng!")
    private String phone;
    @Email(message = "Email không đúng định dạng!")
    @Size(max = 150, message = "Email tối đa 150 ký tự")
    private String email;
    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String address;
    @Pattern(regexp = "^$|^[0-9]{9,12}$", message = "Số CMND/CCCD gồm 9 đến 12 chữ số!")
    private String idNumber;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past(message = "Ngày sinh phải là ngày trong quá khứ!")
    private LocalDate dateOfBirth;
    private Long genderId;
    private String genderName;

    @NotEmpty(message = "Vui lòng chọn ít nhất một loại khách hàng!")
    private List<Long> customerTypeIds = new ArrayList<>();
    private List<String> customerTypeNames = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
