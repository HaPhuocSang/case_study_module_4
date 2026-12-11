package com.example.project_web_real_estate.converter.employee_status;

import com.example.project_web_real_estate.dto.EmployeeStatusDto;
import com.example.project_web_real_estate.entity.EmployeeStatus;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class EmployeeStatusDtoToEmployeeStatusConverter implements Converter<EmployeeStatusDto, EmployeeStatus> {
    @Override
    public EmployeeStatus convert(EmployeeStatusDto employeeStatusDto) {
        return new EmployeeStatus(employeeStatusDto.getId(), employeeStatusDto.getEmployeeStatusName());
    }
}
