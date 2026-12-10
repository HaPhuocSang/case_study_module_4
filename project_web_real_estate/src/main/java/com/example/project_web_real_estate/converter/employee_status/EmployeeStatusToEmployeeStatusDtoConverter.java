package com.example.project_web_real_estate.converter.employee_status;

import com.example.project_web_real_estate.dto.EmployeeStatusDto;
import com.example.project_web_real_estate.entity.EmployeeStatus;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class EmployeeStatusToEmployeeStatusDtoConverter implements Converter<EmployeeStatus, EmployeeStatusDto> {
    @Override
    public EmployeeStatusDto convert(EmployeeStatus employeeStatus) {
        return new EmployeeStatusDto(employeeStatus.getId(), employeeStatus.getEmployeeStatusName());
    }
}
