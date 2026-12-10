package com.example.project_web_real_estate.service.employee;

import com.example.project_web_real_estate.dto.EmployeeDto;
import org.springframework.data.domain.Page;

public interface IEmployeeService {
    Page<EmployeeDto> findAll(Integer page, Integer size);
    Page<EmployeeDto> search(String employeeCode, String fullName, String email, Long positionId,Integer page, Integer size);
    EmployeeDto findById(String employeeCode);
    void createEmployee(EmployeeDto employeeDto);
    void updateEmployee(EmployeeDto employeeDto);
    void deleteEmployee(String employeeCode);
}
