package com.example.project_web_real_estate.service.employee_status;

import com.example.project_web_real_estate.converter.employee_status.EmployeeStatusToEmployeeStatusDtoConverter;
import com.example.project_web_real_estate.dto.EmployeeStatusDto;
import com.example.project_web_real_estate.entity.EmployeeStatus;
import com.example.project_web_real_estate.repository.IEmployeeStatusRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EmployeeStatusService implements IEmployeeStatusService{
    private final IEmployeeStatusRepository employeeStatusRepository;
    private final EmployeeStatusToEmployeeStatusDtoConverter employeeStatusToEmployeeStatusDtoConverter;

    public EmployeeStatusService(IEmployeeStatusRepository employeeStatusRepository, EmployeeStatusToEmployeeStatusDtoConverter employeeStatusToEmployeeStatusDtoConverter) {
        this.employeeStatusRepository = employeeStatusRepository;
        this.employeeStatusToEmployeeStatusDtoConverter = employeeStatusToEmployeeStatusDtoConverter;
    }

    @Override
    public Iterable<EmployeeStatusDto> findAll() {
        List<EmployeeStatus> employeeStatuses = employeeStatusRepository.findAll();
        List<EmployeeStatusDto> employeeStatusDtos = new ArrayList<>();
        for(EmployeeStatus employeeStatus : employeeStatuses){
            employeeStatusDtos.add(employeeStatusToEmployeeStatusDtoConverter.convert(employeeStatus));
        }
        return employeeStatusDtos;
    }
}
