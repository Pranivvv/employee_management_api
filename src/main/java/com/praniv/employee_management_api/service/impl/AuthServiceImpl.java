package com.praniv.employee_management_api.service.impl;

import com.praniv.employee_management_api.dto.AuthResponse;
import com.praniv.employee_management_api.dto.LoginRequest;
import com.praniv.employee_management_api.dto.RegisterRequest;
import com.praniv.employee_management_api.entity.User;
import com.praniv.employee_management_api.exception.BadRequestException;
import com.praniv.employee_management_api.repository.UserRepository;
import com.praniv.employee_management_api.security.JwtService;
import com.praniv.employee_management_api.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthServiceImpl(UserRepository userRepository,
						   PasswordEncoder passwordEncoder,
						   AuthenticationManager authenticationManager,
						   JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Override
	public AuthResponse register(RegisterRequest request) {
		if (userRepository.existsByUsername(request.getUsername())) {
			throw new BadRequestException("Username already exists.");
		}
		User user = new User();
		user.setUsername(request.getUsername());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setRole(request.getRole());
		userRepository.save(user);
		String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
		return new AuthResponse(token, "Bearer");
	}

	@Override
	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
		User user = userRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new BadRequestException("Invalid credentials."));
		String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
		return new AuthResponse(token, "Bearer");
	}
}
