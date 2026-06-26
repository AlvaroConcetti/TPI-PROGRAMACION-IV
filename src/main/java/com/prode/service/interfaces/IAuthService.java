package com.prode.service.interfaces;

import com.prode.dto.auth.AuthResponse;
import com.prode.dto.auth.LoginRequest;
import com.prode.dto.auth.RegistroRequest;

public interface IAuthService {

    AuthResponse registrar(RegistroRequest dto);

    AuthResponse login(LoginRequest dto);
}
