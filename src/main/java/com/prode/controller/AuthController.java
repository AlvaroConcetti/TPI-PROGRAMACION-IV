package com.prode.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.prode.common.BaseResponse;
import com.prode.dto.auth.AuthResponse;
import com.prode.dto.auth.LoginRequest;
import com.prode.dto.auth.RegistroRequest;
import com.prode.service.interfaces.IAuthService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro y login con JWT (RF1)")
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/register")
    public ResponseEntity<BaseResponse<AuthResponse>> register(@Valid @RequestBody RegistroRequest dto) {
        AuthResponse auth = authService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.ok(auth, "Usuario registrado correctamente"));
    }

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest dto) {
        AuthResponse auth = authService.login(dto);
        return ResponseEntity.ok(BaseResponse.ok(auth, "Autenticación exitosa"));
    }
}
