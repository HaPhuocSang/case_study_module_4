package com.example.project_web_real_estate.repository;

import com.example.project_web_real_estate.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IEmployeeRepository extends JpaRepository<Employee, String> {
    @Query("SELECT e FROM Employee e JOIN e.account a WHERE a.isDeleted = false AND a.role.roleName <> 'ROLE_ADMIN'")
    Page<Employee> findAllEmployeesNotDeleted(Pageable pageable);
    @Query("SELECT e FROM Employee e JOIN e.account a WHERE a.isDeleted = false AND a.role.roleName <> 'ROLE_ADMIN' AND (:employeeCode IS NULL OR :employeeCode = '' OR LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :employeeCode, '%')))  AND (:fullName IS NULL OR :fullName = '' OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))) AND (:email IS NULL OR :email = '' OR LOWER(e.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND (:positionId IS NULL OR e.position.id = :positionId)")
    Page<Employee> searchEmployees(@Param("employeeCode") String employeeCode, @Param("fullName") String fullName, @Param("email") String email, @Param("positionId") Long positionId, Pageable pageable);
    @Query("SELECT e FROM Employee e JOIN e.account a WHERE e.employeeCode = :employeeCode AND a.isDeleted = false AND a.role.roleName <> 'ROLE_ADMIN'")
    Employee findEmployeeNotDeleted(@Param("employeeCode") String employeeCode);
    @Query("SELECT e FROM Employee e JOIN e.account a WHERE a.username = :username AND a.isDeleted = false")
    Employee findEmployeeNotDeletedByAccountUsername(@Param("username") String username);
    @Query("SELECT e FROM Employee e JOIN e.account a WHERE e.employeeCode = :employeeCode AND a.isDeleted = false AND a.role.roleName = 'ROLE_ADMIN'")
    Employee findEmployeeIsAdminNotDeleted(@Param("employeeCode") String employeeCode);
}
