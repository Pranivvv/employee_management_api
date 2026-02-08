package com.praniv.employee_management_api.service.impl;

import com.praniv.employee_management_api.dto.EmployeeRequest;
import com.praniv.employee_management_api.dto.EmployeeResponse;
import com.praniv.employee_management_api.entity.Employee;
import com.praniv.employee_management_api.exception.BadRequestException;
import com.praniv.employee_management_api.exception.ResourceNotFoundException;
import com.praniv.employee_management_api.repository.EmployeeRepository;
import com.praniv.employee_management_api.service.EmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class EmployeeServiceImpl implements EmployeeService {

	private final EmployeeRepository employeeRepository;

	public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
		this.employeeRepository = employeeRepository;
	}

	@Override
	public EmployeeResponse createEmployee(EmployeeRequest request) {
		if (employeeRepository.existsByEmail(request.getEmail())) {
			throw new BadRequestException("Email already exists.");
		}
		Employee employee = new Employee();
		applyRequest(employee, request);
		return toResponse(employeeRepository.save(employee));
	}

	@Override
	public EmployeeResponse getEmployeeById(Long id) {
		Employee employee = employeeRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
		return toResponse(employee);
	}

	@Override
	public Page<EmployeeResponse> getAllEmployees(int page, int size, String sortBy, String sortDir) {
		Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.DESC.name())
				? Sort.by(sortBy).descending()
				: Sort.by(sortBy).ascending();
		PageRequest pageRequest = PageRequest.of(page, size, sort);
		return employeeRepository.findAll(pageRequest).map(this::toResponse);
	}

	@Override
	public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
		Employee employee = employeeRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
		if (!employee.getEmail().equalsIgnoreCase(request.getEmail())
				&& employeeRepository.existsByEmail(request.getEmail())) {
			throw new BadRequestException("Email already exists.");
		}
		applyRequest(employee, request);
		return toResponse(employeeRepository.save(employee));
	}

	@Override
	public void deleteEmployee(Long id) {
		Employee employee = employeeRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
		employeeRepository.delete(employee);
	}

	private void applyRequest(Employee employee, EmployeeRequest request) {
		employee.setFirstName(request.getFirstName());
		employee.setLastName(request.getLastName());
		employee.setEmail(request.getEmail());
		employee.setDepartment(request.getDepartment());
		employee.setSalary(request.getSalary());
	}

	private EmployeeResponse toResponse(Employee employee) {
		EmployeeResponse response = new EmployeeResponse();
		response.setId(employee.getId());
		response.setFirstName(employee.getFirstName());
		response.setLastName(employee.getLastName());
		response.setEmail(employee.getEmail());
		response.setDepartment(employee.getDepartment());
		response.setSalary(employee.getSalary());
		response.setCreatedAt(employee.getCreatedAt());
		response.setUpdatedAt(employee.getUpdatedAt());
		return response;
	}
}
