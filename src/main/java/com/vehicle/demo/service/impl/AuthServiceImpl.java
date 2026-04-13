package com.vehicle.demo.service.impl;

import com.vehicle.demo.dto.LoginRequestDTO;
import com.vehicle.demo.dto.LoginResponseDTO;
import com.vehicle.demo.entity.User;
import com.vehicle.demo.exception.ResourceNotFoundException;
import com.vehicle.demo.repository.UserRepository;
import com.vehicle.demo.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid username or password"));

        // Simple password check (plain text for now)
        if (!user.getPassword().equals(request.getPassword())) {
            throw new ResourceNotFoundException("Invalid username or password");
        }

        // Simple token = username + timestamp (no JWT for now)
        String token = user.getUsername() + "_" + System.currentTimeMillis();

        return new LoginResponseDTO(token, user.getUsername(), user.getRole());
    }
}