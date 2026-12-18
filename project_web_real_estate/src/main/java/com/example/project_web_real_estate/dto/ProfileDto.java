package com.example.project_web_real_estate.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDto {
    private String employeeCode;
    @NotBlank(message = "Họ và tên không được để trống!")
    @Size(max = 100, message = "Họ và tên tối đa 100 kí tự!")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "Họ và tên không được chứa kí tự đặc biệt!")
    private String fullName;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Ngày sinh không được để trống!")
    @Past(message = "Ngày sinh phải là ngày trong quá khứ!")
    private LocalDate birthday;
    @NotBlank(message = "Địa chỉ không được để trống!")
    private String address;
    @Email(message = "Email không đúng định dạng!")
    @NotBlank(message = "Email không được để trống!")
    private String email;
    @NotBlank(message = "Số điện thoại không được để trống!")
    @Pattern(regexp = "^0[0-9]{9}$", message = "Số điện thoại không đúng định dạng!")
    private String phone;
    private String positionName;
    private String employeeStatusName;
    @NotNull(message = "Xin mời nhập giới tính!")
    private Long genderId;
    private String genderName;
}
