package com.employee_management.mapper;



import com.employee_management.dto.EmployeeRequest;
import com.employee_management.dto.EmployeeResponse;
import com.employee_management.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
     //Converts DTO into Entity
    Employee toEntity(EmployeeRequest request);
   //Converts Entity into DTO
    EmployeeResponse toResponse(Employee employee);

    void updateEmployee(
            EmployeeRequest request,
            @MappingTarget Employee employee
    );
}
