package com.prode.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.prode.common.enums.Rol;
import com.prode.common.exception.ConflictException;
import com.prode.common.exception.UnauthorizedException;
import com.prode.dto.auth.AuthResponse;
import com.prode.dto.auth.LoginRequest;
import com.prode.dto.auth.RegistroRequest;
import com.prode.model.Usuario;
import com.prode.repository.UsuarioRepository;
import com.prode.security.JwtService;
import com.prode.service.interfaces.IAuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements IAuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public AuthResponse registrar(RegistroRequest dto) {
        String email = dto.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictException("Ya existe un usuario con el email " + email);
        }
        // La contrasena se guarda hasheada (BCrypt), nunca en texto plano.
        Usuario usuario = Usuario.builder()
                .nombre(dto.getNombre().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .rol(Rol.USER)
                .build();
        Usuario guardado = usuarioRepository.save(usuario);
        return construirRespuesta(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest dto) {
        String email = dto.getEmail().trim().toLowerCase();

        // Mismo mensaje si falla el email o la clave, para no filtrar cual existe.
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));
        if (!passwordEncoder.matches(dto.getPassword(), usuario.getPasswordHash())) {
            throw new UnauthorizedException("Credenciales inválidas");
        }
        return construirRespuesta(usuario);
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        return AuthResponse.builder()
                .token(jwtService.generateToken(usuario))
                .tipo("Bearer")
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .rol(usuario.getRol().name())
                .expiraEnMs(jwtService.getExpirationMs())
                .build();
    }
}
