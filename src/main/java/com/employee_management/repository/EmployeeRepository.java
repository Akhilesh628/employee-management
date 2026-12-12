package com.employee_management.repository;



import com.employee_management.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {


    boolean existsByEmail(String email);

    // Search employees by department with pagination
    Page<Employee> findByDepartmentContainingIgnoreCase(
            String department,
            Pageable pageable
    );
}