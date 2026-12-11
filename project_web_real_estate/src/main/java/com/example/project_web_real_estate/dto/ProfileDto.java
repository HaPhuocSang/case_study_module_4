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
    @NotBlank(message = "Xin m?i nh?p ??y ?? thông tin!")
    @Size(max = 100, message = "H? và tên t?i ?a 100 ký t?!")
    @Pattern(regexp = "^[\\p{L} ]*$", message = "H? và tên không ???c ch?a ký t? ??c bi?t!")
    private String fullName;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Ngày sinh không ???c ?? tr?ng!")
    @Past(message = "Ngày sinh ph?i là ngày trong quá kh?!")
    private LocalDate birthday;
    @NotBlank(message = "??a ch? không ???c ?? tr?ng!")
    private String address;
    @Email(message = "Email không ?úng ??nh d?ng!")
    @NotBlank(message = "Email không ???c ?? tr?ng!")
    private String email;
    @NotBlank(message = "S? ?i?n tho?i không ???c ?? tr?ng!")
    @Pattern(regexp = "^0[0-9]{9}$", message = "S? ?i?n tho?i không ?úng ??nh d?ng!")
    private String phone;
    private String positionName;
    private String employeeStatusName;
    @NotNull(message = "Xin m?i nh?p gi?i tính!")
    private Long genderId;
    private String genderName;
}
