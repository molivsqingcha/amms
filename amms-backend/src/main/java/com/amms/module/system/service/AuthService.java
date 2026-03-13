package com.amms.module.system.service;

import com.amms.module.system.dto.LoginRequest;
import com.amms.module.system.dto.LoginResponse;
import com.amms.module.system.dto.RegisterRequest;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void register(RegisterRequest request);
}
