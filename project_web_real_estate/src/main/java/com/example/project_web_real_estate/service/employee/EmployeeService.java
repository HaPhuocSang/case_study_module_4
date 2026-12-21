package com.example.project_web_real_estate.service.employee;

import com.example.project_web_real_estate.converter.employee.EmployeeToEmployeeDtoConverter;
import com.example.project_web_real_estate.dto.EmployeeDto;
import com.example.project_web_real_estate.entity.*;
import com.example.project_web_real_estate.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService implements IEmployeeService{
    private final IEmployeeRepository employeeRepository;
    private final IPositionRepository positionRepository;
    private final IEmployeeStatusRepository employeeStatusRepository;
    private final IGenderRepository genderRepository;
    private final IAccountRepository accountRepository;
    private final IRoleRepository roleRepository;
    private final EmployeeToEmployeeDtoConverter employeeToEmployeeDtoConverter;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(IEmployeeRepository employeeRepository, IPositionRepository positionRepository, IEmployeeStatusRepository employeeStatusRepository, IGenderRepository genderRepository, IAccountRepository accountRepository, IRoleRepository roleRepository, EmployeeToEmployeeDtoConverter employeeToEmployeeDtoConverter, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.positionRepository = positionRepository;
        this.employeeStatusRepository = employeeStatusRepository;
        this.genderRepository = genderRepository;
        this.accountRepository = accountRepository;
        this.roleRepository = roleRepository;
        this.employeeToEmployeeDtoConverter = employeeToEmployeeDtoConverter;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Page<EmployeeDto> findAll(Integer page, Integer size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("updatedAt").descending());
        return employeeRepository.findAllEmployeesNotDeleted(pageable).map(employeeToEmployeeDtoConverter::convert);
    }

    @Override
    public Page<EmployeeDto> search(String employeeCode, String fullName, String email, Long positionId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), size, Sort.by("updatedAt").descending());
        return employeeRepository.searchEmployees(employeeCode, fullName, email, positionId, pageable).map(employeeToEmployeeDtoConverter::convert);
    }

    @Override
    public EmployeeDto findById(String employeeCode) {
        Employee employee = employeeRepository.findEmployeeNotDeleted(employeeCode);
        if(employee == null){
            throw new IllegalArgumentException("Không tìm thấy nhân viên này!");
        }
        return employeeToEmployeeDtoConverter.convert(employee);
    }

    @Override
    @Transactional
    public void createEmployee(EmployeeDto employeeDto) {
        if (accountRepository.existsByUsername(employeeDto.getUsername())) {
            throw new IllegalArgumentException("Tài khoản này đã tồn tại!");
        }
        Role role = roleRepository.findByRoleName("ROLE_EMPLOYEE");
        if (role == null) {
            throw new IllegalArgumentException("Không tìm thấy quyền này!");
        }
        Position position = findPosition(employeeDto.getPositionId());
        EmployeeStatus status = findStatus(employeeDto.getEmployeeStatusId());
        Gender gender = findGender(employeeDto.getGenderId());
        Account account = new Account(employeeDto.getUsername(), passwordEncoder.encode("123456"), role, false);
        accountRepository.save(account);
        Employee employee = new Employee(generateEmployeeCode(), employeeDto.getFullName(), employeeDto.getBirthday(), employeeDto.getAddress(), employeeDto.getEmail(), employeeDto.getPhone(), null, null, account, status, position, gender);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void updateEmployee(EmployeeDto employeeDto) {
        Employee employee = employeeRepository.findEmployeeNotDeleted(employeeDto.getEmployeeCode());
        if (employee == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên này!");
        }
        Position position = findPosition(employeeDto.getPositionId());
        EmployeeStatus status = findStatus(employeeDto.getEmployeeStatusId());
        Gender gender = findGender(employeeDto.getGenderId());
        employee.setFullName(employeeDto.getFullName());
        employee.setBirthday(employeeDto.getBirthday());
        employee.setAddress(employeeDto.getAddress());
        employee.setEmail(employeeDto.getEmail());
        employee.setPhone(employeeDto.getPhone());
        employee.setPosition(position);
        employee.setGender(gender);
        employee.setEmployeeStatus(status);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deleteEmployee(String employeeCode) {
        Employee employee = employeeRepository.findEmployeeNotDeleted(employeeCode);
        if (employee == null) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên này!");
        }
        Account account = employee.getAccount();
        account.setIsDeleted(true);
        employee.setAccount(account);
        employeeRepository.save(employee);
    }

    private Position findPosition(Long id) {
        return positionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vị trí này!"));
    }

    private EmployeeStatus findStatus(Long id) {
        return employeeStatusRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy trạng thái này!"));
    }

    private Gender findGender(Long id) {
        return genderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giới tính này!"));
    }

    private String generateEmployeeCode() {
        String employeeCode;
        do {
            int randomNumber = (int) (Math.random() * 900) + 100;
            employeeCode = "MNV-" + randomNumber;
        } while (employeeRepository.existsById(employeeCode));
        return employeeCode;
    }
}
