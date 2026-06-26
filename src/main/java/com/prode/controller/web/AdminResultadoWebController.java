package com.prode.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.prode.service.interfaces.IPartidoService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

// Vista de solo lectura para que el admin verifique los partidos y sus resultados.
@Controller
@RequestMapping("/admin/resultados")
@RequiredArgsConstructor
public class AdminResultadoWebController {

    private final IPartidoService partidoService;

    @GetMapping
    public String lista(HttpSession session, Model model) {
        WebSessionUser usuario = (WebSessionUser) session.getAttribute(WebAuthController.SESSION_USER);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (!usuario.isAdmin()) {
            return "redirect:/partidos";
        }
        model.addAttribute("usuario", usuario);
        model.addAttribute("partidos", partidoService.listar(null));
        return "admin/resultados";
    }
}
