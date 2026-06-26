package com.prode.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.prode.common.exception.CustomException;
import com.prode.dto.fecha.FechaRequest;
import com.prode.service.interfaces.IFechaService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/fechas")
@RequiredArgsConstructor
public class AdminFechaWebController {

    private final IFechaService fechaService;

    @GetMapping
    public String lista(HttpSession session, Model model) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        model.addAttribute("usuario", usuarioDeSesion(session));
        model.addAttribute("fechas", fechaService.listar(null));
        return "admin/fechas";
    }

    @PostMapping
    public String crear(@RequestParam String nombre, HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            fechaService.crear(new FechaRequest(nombre));
            ra.addFlashAttribute("mensajeExito", "Fecha creada correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/fechas";
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Long id, @RequestParam String nombre,
                         HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            fechaService.actualizar(id, new FechaRequest(nombre));
            ra.addFlashAttribute("mensajeExito", "Fecha actualizada correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/fechas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        String redir = exigirAdmin(session);
        if (redir != null) {
            return redir;
        }
        try {
            fechaService.eliminar(id);
            ra.addFlashAttribute("mensajeExito", "Fecha eliminada correctamente");
        } catch (CustomException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/fechas";
    }

    private String exigirAdmin(HttpSession session) {
        WebSessionUser usuario = usuarioDeSesion(session);
        if (usuario == null) {
            return "redirect:/login";
        }
        if (!usuario.isAdmin()) {
            return "redirect:/partidos";
        }
        return null;
    }

    private WebSessionUser usuarioDeSesion(HttpSession session) {
        return (WebSessionUser) session.getAttribute(WebAuthController.SESSION_USER);
    }
}
