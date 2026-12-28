package com.nova.banking.auth.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.nova.banking.auth.dto.AuthResponse;
import com.nova.banking.auth.dto.LoginRequest;
import com.nova.banking.auth.dto.RefreshRequest;
import com.nova.banking.auth.dto.RegisterRequest;

@Service
public interface IAuthService {

	Long register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshRequest request);

    //void logout(String accessToken);

    void logoutAllDevices(String accessToken);

    List<String> getActiveSessions(String accessToken);
}
