package com.employee_management.service;

import com.employee_management.dto.EmployeeRequest;
import com.employee_management.dto.EmployeeResponse;
import com.employee_management.entity.Employee;
import com.employee_management.exception.DuplicateEmailException;
import com.employee_management.exception.ResourceNotFoundException;
import com.employee_management.mapper.EmployeeMapper;
import com.employee_management.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;
    private final   EmployeeMapper mapper;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(
                    "Email already exists: " + request.getEmail());
        }

        Employee employee = mapper.toEntity(request);

        Employee savedEmployee = repository.save(employee);

        return mapper.toResponse(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployee(Long id) {

        Employee employee = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with ID: " + id));

        return mapper.toResponse(employee);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(
            int page,
            int size,
            String sortBy,
            String direction,
            String department) {

        // Validate pagination
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be >= 0 and size must be between 1 and 100"
            );
        }

        // Allow only valid sorting fields
        List<String> allowedFields = List.of(
                "id", "name", "email", "department", "salary"
        );

        if (!allowedFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        // Sorting direction
        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        // Create pagination and sorting object
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<Employee> employees;

        // Search by department or get all employees
        if (department != null && !department.isBlank()) {

            employees = repository
                    .findByDepartmentContainingIgnoreCase(
                            department, pageable
                    );

        } else {

            employees = repository.findAll(pageable);
        }

        // Convert Entity to DTO
        return employees.map(mapper::toResponse);
    }


    @Override
    public EmployeeResponse updateEmployee(
            Long id, EmployeeRequest request) {

        Employee employee = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with ID: " + id));

        if (!employee.getEmail().equalsIgnoreCase(request.getEmail())
                && repository.existsByEmail(request.getEmail())) {

            throw new DuplicateEmailException(
                    "Email already exists: " + request.getEmail());
        }

        mapper.updateEmployee(request, employee);

        Employee updatedEmployee = repository.save(employee);

        return mapper.toResponse(updatedEmployee);
    }

    @Override
    public void deleteEmployee(Long id) {

        Employee employee = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with ID: " + id));

        repository.delete(employee);
    }
}