package com.prode.controller.web;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class WebSessionUser {

    private final String nombre;

    private final String email;

    private final String rol;

    public boolean isAdmin() {
        return "ADMIN".equals(rol);
    }

    public String getDisplay() {
        return (nombre != null && !nombre.isBlank()) ? nombre : email;
    }
}
