package com.praniv.employee_management_api.service;

import com.praniv.employee_management_api.dto.EmployeeRequest;
import com.praniv.employee_management_api.dto.EmployeeResponse;
import org.springframework.data.domain.Page;

public interface EmployeeService {
	EmployeeResponse createEmployee(EmployeeRequest request);
	EmployeeResponse getEmployeeById(Long id);
	Page<EmployeeResponse> getAllEmployees(int page, int size, String sortBy, String sortDir);
	EmployeeResponse updateEmployee(Long id, EmployeeRequest request);
	void deleteEmployee(Long id);
}
