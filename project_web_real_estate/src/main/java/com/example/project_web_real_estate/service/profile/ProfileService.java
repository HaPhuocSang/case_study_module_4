package com.example.project_web_real_estate.service.profile;

import com.example.project_web_real_estate.dto.ChangePasswordDto;
import com.example.project_web_real_estate.dto.ProfileDto;
import com.example.project_web_real_estate.entity.Account;
import com.example.project_web_real_estate.entity.Employee;
import com.example.project_web_real_estate.entity.Gender;
import com.example.project_web_real_estate.repository.IAccountRepository;
import com.example.project_web_real_estate.repository.IEmployeeRepository;
import com.example.project_web_real_estate.repository.IGenderRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService implements IProfileService {
    private final IEmployeeRepository employeeRepository;
    private final IAccountRepository accountRepository;
    private final IGenderRepository genderRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(IEmployeeRepository employeeRepository, IAccountRepository accountRepository, IGenderRepository genderRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.accountRepository = accountRepository;
        this.genderRepository = genderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private Employee findEmployee(String username) {
        Employee employee = employeeRepository.findEmployeeNotDeletedByAccountUsername(username);
        if (employee == null) {
            throw new IllegalStateException("Không tìm th?y nhân viên này!");
        }
        return employee;
    }

    @Override
    public ProfileDto getProfile(String username) {
        Employee employee = findEmployee(username);
        ProfileDto profileDto = new ProfileDto();
        profileDto.setEmployeeCode(employee.getEmployeeCode());
        profileDto.setFullName(employee.getFullName());
        profileDto.setBirthday(employee.getBirthday());
        profileDto.setEmail(employee.getEmail());
        profileDto.setPhone(employee.getPhone());
        profileDto.setAddress(employee.getAddress());
        profileDto.setGenderId(employee.getGender().getId());
        profileDto.setGenderName(employee.getGender().getGenderName());
        profileDto.setPositionName(employee.getPosition().getPositionName());
        profileDto.setEmployeeStatusName(employee.getEmployeeStatus().getEmployeeStatusName());
        return profileDto;
    }

    @Override
    @Transactional
    public void updateProfile(String username, ProfileDto profileDto) {
        Employee employee = findEmployee(username);
        Gender gender = genderRepository.findById(profileDto.getGenderId()).orElseThrow(() -> new IllegalArgumentException("Gi?i tính không h?p l?!"));
        employee.setFullName(profileDto.getFullName().trim());
        employee.setBirthday(profileDto.getBirthday());
        employee.setEmail(profileDto.getEmail().trim());
        employee.setPhone(profileDto.getPhone().trim());
        employee.setAddress(profileDto.getAddress().trim());
        employee.setGender(gender);
        employeeRepository.save(employee);
    }

    @Override
    public void changePassword(String username, ChangePasswordDto changePasswordDto) {
        Account account = accountRepository.findByUsername(username).orElseThrow(() -> new IllegalStateException("Không tìm th?y tài kho?n!"));
        account.setPassword(passwordEncoder.encode(changePasswordDto.getNewPassword()));
        accountRepository.save(account);
    }
}
