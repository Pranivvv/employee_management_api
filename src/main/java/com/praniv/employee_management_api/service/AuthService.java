package com.praniv.employee_management_api.service;

import com.praniv.employee_management_api.dto.AuthResponse;
import com.praniv.employee_management_api.dto.LoginRequest;
import com.praniv.employee_management_api.dto.RegisterRequest;

public interface AuthService {
	AuthResponse register(RegisterRequest request);
	AuthResponse login(LoginRequest request);
}
