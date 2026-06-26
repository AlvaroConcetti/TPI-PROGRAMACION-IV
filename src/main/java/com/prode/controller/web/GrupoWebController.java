package com.prode.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prode.common.exception.CustomException;
import com.prode.dto.grupo.GrupoRequest;
import com.prode.dto.grupo.GrupoResponse;
import com.prode.service.interfaces.IGrupoService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/grupos")
@RequiredArgsConstructor
public class GrupoWebController {

    private final IGrupoService grupoService;

    @GetMapping
    public String miGrupo(HttpSession session, Model model) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (usuario.isAdmin()) {
            return "redirect:/admin/partidos";
        }
        model.addAttribute("usuario", usuario);
        GrupoResponse grupo = grupoService.miGrupo(usuario.getEmail());
        model.addAttribute("grupo", grupo);
        if (grupo != null) {
            model.addAttribute("ranking", grupoService.rankingDeMiGrupo(usuario.getEmail()));
        }
        return "grupo";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam String nombre, HttpSession session, RedirectAttributes ra) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        try {
            grupoService.crear(usuario.getEmail(), new GrupoRequest(nombre));
            ra.addFlashAttribute("mensajeExito", "Grupo creado correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/grupos";
    }

    @PostMapping("/unirse")
    public String unirse(@RequestParam String codigo, HttpSession session, RedirectAttributes ra) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        try {
            grupoService.unirse(usuario.getEmail(), codigo);
            ra.addFlashAttribute("mensajeExito", "Te uniste al grupo correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/grupos";
    }

    @PostMapping("/salir")
    public String salir(HttpSession session, RedirectAttributes ra) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        try {
            grupoService.salir(usuario.getEmail());
            ra.addFlashAttribute("mensajeExito", "Saliste del grupo correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/grupos";
    }

    private WebSessionUser usuarioDeSesion(HttpSession session) {
        return (WebSessionUser) session.getAttribute(WebAuthController.SESSION_USER);
    }
}
