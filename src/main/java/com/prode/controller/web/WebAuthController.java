package com.prode.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.prode.common.exception.CustomException;
import com.prode.dto.auth.AuthResponse;
import com.prode.dto.auth.LoginRequest;
import com.prode.dto.auth.RegistroRequest;
import com.prode.service.interfaces.IAuthService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class WebAuthController {

    public static final String SESSION_USER = "usuarioSesion";

    private final IAuthService authService;

    @GetMapping("/login")
    public String loginForm(Model model) {
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginRequest());
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("loginForm") LoginRequest form, HttpSession session, Model model) {
        try {
            AuthResponse auth = authService.login(form);
            abrirSesion(session, auth);
            return destinoSegunRol(auth);
        } catch (CustomException ex) {
            model.addAttribute("error", ex.getMessage());
            return "login";
        }
    }

    @GetMapping("/registro")
    public String registroForm(Model model) {
        if (!model.containsAttribute("registroForm")) {
            model.addAttribute("registroForm", new RegistroRequest());
        }
        return "registro";
    }

    @PostMapping("/registro")
    public String registro(@Valid @ModelAttribute("registroForm") RegistroRequest form,
                           BindingResult binding, HttpSession session, Model model) {
        if (binding.hasErrors()) {
            return "registro";
        }
        try {
            AuthResponse auth = authService.registrar(form);
            abrirSesion(session, auth);
            return "redirect:/partidos";
        } catch (CustomException ex) {
            model.addAttribute("error", ex.getMessage());
            return "registro";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    private void abrirSesion(HttpSession session, AuthResponse auth) {
        session.setAttribute(SESSION_USER,
                new WebSessionUser(auth.getNombre(), auth.getEmail(), auth.getRol()));
    }

    private String destinoSegunRol(AuthResponse auth) {
        return "ADMIN".equals(auth.getRol()) ? "redirect:/admin/partidos" : "redirect:/partidos";
    }
}
