package com.example.project_web_real_estate.converter.employee;

import com.example.project_web_real_estate.dto.EmployeeDto;
import com.example.project_web_real_estate.entity.Employee;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class EmployeeToEmployeeDtoConverter implements Converter<Employee, EmployeeDto> {
    @Override
    public EmployeeDto convert(Employee employee) {
        return new  EmployeeDto(employee.getEmployeeCode(), employee.getFullName(), employee.getBirthday(), employee.getAddress(), employee.getEmail(), employee.getPhone(), employee.getCreatedAt(), employee.getUpdatedAt(), employee.getAccount().getUsername(), employee.getEmployeeStatus().getId(), employee.getEmployeeStatus().getEmployeeStatusName(), employee.getPosition().getId(), employee.getPosition().getPositionName(), employee.getGender().getId(), employee.getGender().getGenderName(), employee.getAccount().getRole().getId(), employee.getAccount().getRole().getRoleName(), employee.getAccount().getIsDeleted());
    }
}
