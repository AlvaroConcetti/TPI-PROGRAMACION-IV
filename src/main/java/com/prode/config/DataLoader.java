package com.prode.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.prode.common.enums.Rol;
import com.prode.model.Usuario;
import com.prode.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataLoader {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner cargarAdminInicial() {
        return args -> {
            if (usuarioRepository.existsByEmail(adminEmail)) {
                return;
            }
            Usuario admin = Usuario.builder()
                    .nombre("Administrador")
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .rol(Rol.ADMIN)
                    .build();
            usuarioRepository.save(admin);
            log.info(">> Usuario ADMIN inicial creado: {}", adminEmail);
        };
    }
}
