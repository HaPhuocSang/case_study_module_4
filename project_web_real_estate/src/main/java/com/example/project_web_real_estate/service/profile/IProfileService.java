package com.example.project_web_real_estate.service.profile;

import com.example.project_web_real_estate.dto.ChangePasswordDto;
import com.example.project_web_real_estate.dto.ProfileDto;

public interface IProfileService {
    ProfileDto getProfile(String username);
    void updateProfile(String username, ProfileDto profileDto);
    void changePassword(String username, ChangePasswordDto changePasswordDto);
}
