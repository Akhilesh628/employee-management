package com.employee_management.service;


import com.employee_management.dto.EmployeeRequest;
import com.employee_management.dto.EmployeeResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse getEmployee(Long id);

    Page<EmployeeResponse> getAllEmployees(
            int page,
            int size,
            String sortBy,
            String direction,
            String department
    );

    EmployeeResponse updateEmployee(
            Long id, EmployeeRequest request);

    void deleteEmployee(Long id);
}
