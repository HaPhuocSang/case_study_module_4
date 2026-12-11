package com.example.project_web_real_estate.dto;

import com.example.project_web_real_estate.exception.old_password.ValidOldPassword;
import com.example.project_web_real_estate.exception.repassword.PasswordMatch;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@PasswordMatch(message = "Mật khẩu nhập lại không khớp!")
public class ChangePasswordDto {
    @NotBlank(message = "Xin mời nhập mật khẩu củ!")
    @ValidOldPassword(message = "Mật khẩu củ nhập không đúng!")
    private String oldPassword;
    @NotBlank(message = "Xin mời nhập mật khẩu mới!")
    private String newPassword;
    @NotBlank(message = "Xin mời nhập mật khẩu mới!")
    private String confirmNewPassword;
}
