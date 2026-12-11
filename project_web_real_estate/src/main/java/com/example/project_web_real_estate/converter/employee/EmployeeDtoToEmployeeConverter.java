package com.example.project_web_real_estate.converter.employee;

import com.example.project_web_real_estate.dto.EmployeeDto;
import com.example.project_web_real_estate.entity.*;
import com.example.project_web_real_estate.repository.IEmployeeRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class EmployeeDtoToEmployeeConverter implements Converter<EmployeeDto, Employee> {
    private final IEmployeeRepository employeeRepository;

    public EmployeeDtoToEmployeeConverter(IEmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Employee convert(EmployeeDto employeeDto) {
        return employeeRepository.findEmployeeNotDeleted(employeeDto.getEmployeeCode());
    }
}
