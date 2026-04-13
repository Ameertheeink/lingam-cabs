package com.vehicle.demo.service;

import com.vehicle.demo.dto.LoginRequestDTO;
import com.vehicle.demo.dto.LoginResponseDTO;

public interface AuthService {
    LoginResponseDTO login(LoginRequestDTO request);
}