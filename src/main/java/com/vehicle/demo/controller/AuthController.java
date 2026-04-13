package com.vehicle.demo.controller;

import com.vehicle.demo.dto.ApiResponse;
import com.vehicle.demo.dto.LoginRequestDTO;
import com.vehicle.demo.dto.LoginResponseDTO;
import com.vehicle.demo.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        LoginResponseDTO response = authService.login(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", response));
    }
}